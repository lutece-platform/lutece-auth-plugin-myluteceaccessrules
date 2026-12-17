/*
 * Copyright (c) 2002-2026, City of Paris
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions
 * are met:
 *
 *  1. Redistributions of source code must retain the above copyright notice
 *     and the following disclaimer.
 *
 *  2. Redistributions in binary form must reproduce the above copyright notice
 *     and the following disclaimer in the documentation and/or other materials
 *     provided with the distribution.
 *
 *  3. Neither the name of 'Mairie de Paris' nor 'Lutece' nor the names of its
 *     contributors may be used to endorse or promote products derived from
 *     this software without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
 * AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
 * IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
 * ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDERS OR CONTRIBUTORS BE
 * LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR
 * CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF
 * SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS
 * INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN
 * CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE)
 * ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE
 * POSSIBILITY OF SUCH DAMAGE.
 *"
 * License 1.0
 */
package fr.paris.lutece.plugins.myluteceaccessrules.service;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.xml.parsers.DocumentBuilderFactory;

import org.junit.jupiter.api.Test;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import fr.paris.lutece.portal.business.right.Right;
import fr.paris.lutece.portal.business.right.RightHome;
import fr.paris.lutece.portal.business.user.AdminUserHome;
import fr.paris.lutece.test.LuteceTestCase;
import fr.paris.lutece.util.sql.DAOUtil;

/**
 * The rights declared by myluteceaccessrules.xml are installed by the SQL scripts with the name of the plugin and given
 * to the administrator : the back office menu hides the features whose plugin is not deployed (LUT-36161). The descriptor
 * and the installation script give them the same level
 */
public class AccessRulesRightsTest extends LuteceTestCase
{
    private static final String DESCRIPTOR = "webapp/WEB-INF/plugins/myluteceaccessrules.xml";
    private static final String UPGRADE_SCRIPT = "src/sql/plugins/myluteceaccessrules/upgrade/update_db_myluteceaccessrules-2.0.1-2.1.0.sql";
    private static final String CHANGESET_RIGHT_PLUGIN_NAME = "myluteceaccessrules:update_db_myluteceaccessrules-2.0.1-2.1.0.sql-right-plugin-name";
    private static final String CHANGESET_RIGHT_LEVEL = "myluteceaccessrules:update_db_myluteceaccessrules-2.0.1-2.1.0.sql-right-level";
    private static final String INIT_SCRIPT = "src/sql/plugins/myluteceaccessrules/core/init_core_accessrules.sql";
    private static final String FORMER_PLUGIN_NAME = "accessrules";
    private static final int FORMER_LEVEL = 1;
    private static final int ID_ADMIN = 1;

    /**
     * Each right of the descriptor is installed with the name of the plugin and the administrator has it
     */
    @Test
    public void testDescriptorRightsAreInstalledWithThePluginName( ) throws Exception
    {
        String strPluginName = readDescriptorPluginName( );
        List<String> listRights = readDescriptorRights( );
        assertFalse( "rights of the descriptor", listRights.isEmpty( ) );

        for ( String strRight : listRights )
        {
            Right installed = RightHome.findByPrimaryKey( strRight );
            assertNotNull( "installed right " + strRight, installed );
            assertEquals( strPluginName, installed.getPluginName( ), "plugin of the right " + strRight );
            assertTrue( "right " + strRight + " of the administrator", AdminUserHome.getRightsListForUser( ID_ADMIN ).containsKey( strRight ) );
        }
    }

    /**
     * The upgrade script gives the name of the plugin to a right installed with the former name
     */
    @Test
    public void testUpgradeScriptFixesThePluginNameOfTheRight( ) throws Exception
    {
        String strPluginName = readDescriptorPluginName( );
        String strSql = readChangeset( UPGRADE_SCRIPT, CHANGESET_RIGHT_PLUGIN_NAME );
        List<String> listRights = readDescriptorRights( );

        try
        {
            for ( String strRight : listRights )
            {
                setRightPluginName( strRight, FORMER_PLUGIN_NAME );
            }
            execute( strSql );
            for ( String strRight : listRights )
            {
                assertEquals( strPluginName, RightHome.findByPrimaryKey( strRight ).getPluginName( ),
                        "plugin of the right " + strRight + " after the upgrade" );
            }
        }
        finally
        {
            for ( String strRight : listRights )
            {
                setRightPluginName( strRight, strPluginName );
            }
        }
    }

    /**
     * The descriptor and the installation script give the same level to each right : a right registered from the
     * descriptor (plugin installed from the back office) and a right installed by the script are assigned alike
     */
    @Test
    public void testDescriptorAndInstallationScriptGiveTheSameLevel( ) throws Exception
    {
        String strInitScript = new String( Files.readAllBytes( Paths.get( INIT_SCRIPT ) ), StandardCharsets.UTF_8 );
        Map<String, Integer> mapLevels = readDescriptorLevels( );

        for ( Map.Entry<String, Integer> entry : mapLevels.entrySet( ) )
        {
            Matcher matcher = Pattern.compile( "\\('" + Pattern.quote( entry.getKey( ) ) + "'\\s*,\\s*'[^']*'\\s*,\\s*(\\d+)\\s*," ).matcher( strInitScript );
            assertTrue( "right " + entry.getKey( ) + " in " + INIT_SCRIPT, matcher.find( ) );
            assertEquals( entry.getValue( ).intValue( ), Integer.parseInt( matcher.group( 1 ) ), "level of the right " + entry.getKey( ) + " in " + INIT_SCRIPT );
            assertEquals( entry.getValue( ).intValue( ), RightHome.findByPrimaryKey( entry.getKey( ) ).getLevel( ), "installed level of the right " + entry.getKey( ) );
        }
    }

    /**
     * The upgrade script gives the level of the descriptor to a right installed with the former level 1. An upgrade
     * changeset may only make a right stricter (smaller level), never more permissive
     */
    @Test
    public void testUpgradeScriptFixesTheLevelOfTheRight( ) throws Exception
    {
        String strSql = readChangeset( UPGRADE_SCRIPT, CHANGESET_RIGHT_LEVEL );
        Map<String, Integer> mapLevels = readDescriptorLevels( );
        assertFalse( "the changeset only updates core_admin_right", strSql.toLowerCase( ).matches( "(?s).*(insert|delete|core_user_right).*" ) );
        for ( Map.Entry<String, Integer> entry : mapLevels.entrySet( ) )
        {
            assertTrue( "the changeset makes the right " + entry.getKey( ) + " stricter, never more permissive", entry.getValue( ) < FORMER_LEVEL );
        }

        try
        {
            for ( String strRight : mapLevels.keySet( ) )
            {
                setRightLevel( strRight, FORMER_LEVEL );
            }
            execute( strSql );
            for ( Map.Entry<String, Integer> entry : mapLevels.entrySet( ) )
            {
                assertEquals( entry.getValue( ).intValue( ), RightHome.findByPrimaryKey( entry.getKey( ) ).getLevel( ),
                        "level of the right " + entry.getKey( ) + " after the upgrade" );
            }
        }
        finally
        {
            for ( Map.Entry<String, Integer> entry : mapLevels.entrySet( ) )
            {
                setRightLevel( entry.getKey( ), entry.getValue( ) );
            }
        }
    }

    private static Map<String, Integer> readDescriptorLevels( ) throws Exception
    {
        Map<String, Integer> mapLevels = new LinkedHashMap<>( );
        NodeList features = DocumentBuilderFactory.newInstance( ).newDocumentBuilder( ).parse( new File( DESCRIPTOR ) )
                .getElementsByTagName( "admin-feature" );

        for ( int i = 0; i < features.getLength( ); i++ )
        {
            Element feature = (Element) features.item( i );
            mapLevels.put( feature.getElementsByTagName( "feature-id" ).item( 0 ).getTextContent( ).trim( ),
                    Integer.valueOf( feature.getElementsByTagName( "feature-level" ).item( 0 ).getTextContent( ).trim( ) ) );
        }
        assertFalse( "rights of the descriptor", mapLevels.isEmpty( ) );

        return mapLevels;
    }

    private static void setRightLevel( String strRight, int nLevel )
    {
        try ( DAOUtil daoUtil = new DAOUtil( "UPDATE core_admin_right SET level_right = ? WHERE id_right = ?" ) )
        {
            daoUtil.setInt( 1, nLevel );
            daoUtil.setString( 2, strRight );
            daoUtil.executeUpdate( );
        }
    }

    private static List<String> readDescriptorRights( ) throws Exception
    {
        List<String> listRights = new ArrayList<>( );
        NodeList features = DocumentBuilderFactory.newInstance( ).newDocumentBuilder( ).parse( new File( DESCRIPTOR ) )
                .getElementsByTagName( "admin-feature" );

        for ( int i = 0; i < features.getLength( ); i++ )
        {
            listRights.add( ( (Element) features.item( i ) ).getElementsByTagName( "feature-id" ).item( 0 ).getTextContent( ).trim( ) );
        }

        return listRights;
    }

    private static String readDescriptorPluginName( ) throws Exception
    {
        return DocumentBuilderFactory.newInstance( ).newDocumentBuilder( ).parse( new File( DESCRIPTOR ) ).getDocumentElement( )
                .getElementsByTagName( "name" ).item( 0 ).getTextContent( ).trim( );
    }

    private static String readChangeset( String strFile, String strChangeset ) throws Exception
    {
        assertTrue( "upgrade script " + strFile, Files.exists( Paths.get( strFile ) ) );
        String strScript = new String( Files.readAllBytes( Paths.get( strFile ) ), StandardCharsets.UTF_8 );
        Matcher matcher = Pattern.compile( "-- changeset " + Pattern.quote( strChangeset ) + "\\b[^\\n]*\\n(.*?)(?=\\n-- changeset |\\z)", Pattern.DOTALL )
                .matcher( strScript );
        assertTrue( "changeset " + strChangeset + " in " + strFile, matcher.find( ) );
        return matcher.group( 1 ).replaceAll( "(?m)^--.*$", "" ).trim( );
    }

    private static void execute( String strSql )
    {
        for ( String strStatement : strSql.split( ";" ) )
        {
            if ( !strStatement.isBlank( ) )
            {
                try ( DAOUtil daoUtil = new DAOUtil( strStatement.trim( ) ) )
                {
                    daoUtil.executeUpdate( );
                }
            }
        }
    }

    private static void setRightPluginName( String strRight, String strPluginName )
    {
        try ( DAOUtil daoUtil = new DAOUtil( "UPDATE core_admin_right SET plugin_name = ? WHERE id_right = ?" ) )
        {
            daoUtil.setString( 1, strPluginName );
            daoUtil.setString( 2, strRight );
            daoUtil.executeUpdate( );
        }
    }
}
