/*
 * Copyright (c) 2002-2021, City of Paris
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
 * SUBSTITUTE GOODS OR SERVICES LOSS OF USE, DATA, OR PROFITS OR BUSINESS
 * INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN
 * CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE)
 * ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE
 * POSSIBILITY OF SUCH DAMAGE.
 *
 * License 1.0
 */

package fr.paris.lutece.plugins.myluteceaccessrules.web;


import fr.paris.lutece.plugins.myluteceaccessrules.business.Rule;
import fr.paris.lutece.plugins.myluteceaccessrules.business.RuleHome;
import fr.paris.lutece.portal.business.user.AdminUser;
import fr.paris.lutece.portal.service.admin.AccessDeniedException;
import fr.paris.lutece.portal.service.admin.AdminAuthenticationService;
import fr.paris.lutece.portal.service.security.ISecurityTokenService;
import fr.paris.lutece.portal.service.security.UserNotSignedException;
import java.util.List;
import fr.paris.lutece.test.LuteceTestCase;
import fr.paris.lutece.test.mocks.MockHttpServletRequest;
import fr.paris.lutece.test.mocks.MockHttpServletResponse;
import fr.paris.lutece.test.mocks.MockServletConfig;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;

/**
 * This is the business class test for the object Rule.
 * <p>
 * It runs after the other test classes ({@code junit-platform.properties}): the request scope is shared by all the
 * tests, and the validation errors its tests leave in the request-scoped {@code BindingResult} would make the modify
 * action of a later test fail.
 * </p>
 */
@Order( Integer.MAX_VALUE )
public class RuleJspBeanTest extends LuteceTestCase
{

	private @Inject RuleJspBean instance;
	private @Inject ISecurityTokenService _securityTokenService;

    private static final String TITLE1 = "Title1";
    private static final String TITLE2 = "Title2";
    private static final String DESCRIPTION1 = "Description1";
    private static final String DESCRIPTION2 = "Description2";
	private static final boolean ENABLE1 = true;
    private static final boolean ENABLE2 = false;
	private static final boolean EXTERNAL1 = true;
    private static final boolean EXTERNAL2 = false;
    private static final String MESSAGETODISPLAY1 = "Messagetodisplay1";
    private static final String MESSAGETODISPLAY2 = "Messagetodisplay2";
    private static final String REDIRECTURL1 = "Redirecturl1";
    private static final String REDIRECTURL2 = "Redirecturl2";
    private static final String MARK_ERRORS_DIV = "messages_errors_div";

	@Test
	public void testJspBeans(  ) throws AccessDeniedException
	{	
     	MockHttpServletRequest request = new MockHttpServletRequest();
		MockHttpServletResponse response = new MockHttpServletResponse();
		MockServletConfig config = new MockServletConfig();

		//display admin Rule management JSP
		String html = instance.getManageRules( request );
		assertNotNull(html);

		//display admin Rule creation JSP
		html = instance.getCreateRule( request );
		assertNotNull(html);

		//action create Rule
		request = new MockHttpServletRequest();

        request.addParameter( "title" , TITLE1 );
        request.addParameter( "description" , DESCRIPTION1 );
        request.addParameter( "enable" , String.valueOf( ENABLE1) );
        request.addParameter( "external" , String.valueOf( EXTERNAL1) );
        request.addParameter( "messagetodisplay" , MESSAGETODISPLAY1 );
        request.addParameter( "redirecturl" , REDIRECTURL1 );
		request.addParameter("action","createRule");
        request.addParameter( "token", _securityTokenService.getToken( request, "createRule" ));
		request.setMethod( "POST" );
		response = new MockHttpServletResponse( );
		AdminUser adminUser = new AdminUser( );
		adminUser.setAccessCode( "admin" );

		try 
		{
			AdminAuthenticationService.getInstance( ).registerUser(request, adminUser);
			html = instance.processController( request, response );
			
			// MockResponse object does not redirect, result is always null
			assertNull( html );
		}
		catch (AccessDeniedException e)
		{
			fail("access denied");
		}
		catch (UserNotSignedException e) 
		{
			fail("user not signed in");
		}

		//display modify Rule JSP
		request = new MockHttpServletRequest();
        request.addParameter( "title" , TITLE1 );
        request.addParameter( "description" , DESCRIPTION1 );
        request.addParameter( "enable" , String.valueOf( ENABLE1) );
        request.addParameter( "external" , String.valueOf( EXTERNAL1) );
        request.addParameter( "messagetodisplay" , MESSAGETODISPLAY1 );
        request.addParameter( "redirecturl" , REDIRECTURL1 );
		List<Integer> listIds = RuleHome.getIdRulesList();
        assertTrue( !listIds.isEmpty( ) );
        request.addParameter( "id", String.valueOf( listIds.get( 0 ) ) );

		assertNotNull( instance.getModifyRule( request ) );

		//action modify Rule
		request = new MockHttpServletRequest();
		response = new MockHttpServletResponse();
        request.addParameter( "title" , TITLE2 );
        request.addParameter( "description" , DESCRIPTION2 );
        request.addParameter( "enable" , String.valueOf( ENABLE2) );
        request.addParameter( "external" , String.valueOf( EXTERNAL2) );
        request.addParameter( "messagetodisplay" , MESSAGETODISPLAY2 );
        request.addParameter( "redirecturl" , REDIRECTURL2 );
		request.setRequestURI("jsp/admin/plugins/example/ManageRules.jsp");
		//important pour que MVCController sache quelle action effectuer, sinon, il redirigera vers createRule, qui est l'action par défaut
		request.addParameter("action","modifyRule");
		request.addParameter( "token", _securityTokenService.getToken( request, "modifyRule" ));
		adminUser = new AdminUser();
		adminUser.setAccessCode("admin");

		try 
		{
			AdminAuthenticationService.getInstance( ).registerUser(request, adminUser);
			html = instance.processController( request, response );

			// MockResponse object does not redirect, result is always null
			assertNull( html );
		}
		catch (AccessDeniedException e)
		{
			fail("access denied");
		}
		catch (UserNotSignedException e) 
		{
			fail("user not signed in");
		}
		
		//get remove Rule
		request = new MockHttpServletRequest();
        //request.setRequestURI("jsp/admin/plugins/example/ManageRules.jsp");
        request.addParameter( "id", String.valueOf( listIds.get( 0 ) ) );
		request.addParameter("action","confirmRemoveRule");
		assertNotNull( instance.getModifyRule( request ) );
				
		//do remove Rule
		request = new MockHttpServletRequest();
		response = new MockHttpServletResponse();
		request.setRequestURI("jsp/admin/plugins/example/ManageRulets.jsp");
		//important pour que MVCController sache quelle action effectuer, sinon, il redirigera vers createRule, qui est l'action par défaut
		request.addParameter("action","removeRule");
		request.addParameter( "token", _securityTokenService.getToken( request, "removeRule" ));
		request.addParameter( "id", String.valueOf( listIds.get( 0 ) ) );
		request.setMethod("POST");
		adminUser = new AdminUser();
		adminUser.setAccessCode("admin");

		try 
		{
			AdminAuthenticationService.getInstance( ).registerUser(request, adminUser);
			html = instance.processController( request, response );

			// MockResponse object does not redirect, result is always null
			assertNull( html );
		}
		catch (AccessDeniedException e)
		{
			fail("access denied");
		}
		catch (UserNotSignedException e) 
		{
			fail("user not signed in");
		}	
     
     }

    /**
     * A rule created with an empty title shows the creation form again with the error and the values typed.
     *
     * @throws Exception
     *             if the controller fails
     */
    @Test
    public void testCreateRuleWithEmptyTitleShowsErrors( ) throws Exception
    {
        MockHttpServletRequest request = new MockHttpServletRequest( );
        request.addParameter( "title", "" );
        request.addParameter( "description", DESCRIPTION1 );
        request.addParameter( "action", "createRule" );
        request.addParameter( "token", _securityTokenService.getToken( request, "createRule" ) );
        request.setMethod( "POST" );
        AdminUser adminUser = new AdminUser( );
        adminUser.setAccessCode( "admin" );
        AdminAuthenticationService.getInstance( ).registerUser( request, adminUser );
        int nRulesBefore = RuleHome.getIdRulesList( ).size( );

        String html = instance.processController( request, new MockHttpServletResponse( ) );

        assertNotNull( html );
        assertTrue( html.contains( MARK_ERRORS_DIV ), "the validation error is shown" );
        assertTrue( html.contains( "value=\"" + DESCRIPTION1 + "\"" ), "the description typed is kept" );
        assertEquals( nRulesBefore, RuleHome.getIdRulesList( ).size( ), "no rule is created" );
    }

    /**
     * A rule modified with an empty title shows the modification form again with the error and the values typed.
     *
     * @throws Exception
     *             if the controller fails
     */
    @Test
    public void testModifyRuleWithEmptyTitleShowsErrors( ) throws Exception
    {
        Rule rule = new Rule( );
        rule.setTitle( TITLE1 );
        rule.setDescription( DESCRIPTION1 );
        RuleHome.create( rule );

        try
        {
            MockHttpServletRequest request = new MockHttpServletRequest( );
            request.addParameter( "id", String.valueOf( rule.getId( ) ) );
            request.addParameter( "title", "" );
            request.addParameter( "description", DESCRIPTION2 );
            request.addParameter( "action", "modifyRule" );
            request.addParameter( "token", _securityTokenService.getToken( request, "modifyRule" ) );
            request.setMethod( "POST" );
            AdminUser adminUser = new AdminUser( );
            adminUser.setAccessCode( "admin" );
            AdminAuthenticationService.getInstance( ).registerUser( request, adminUser );

            String html = instance.processController( request, new MockHttpServletResponse( ) );

            assertNotNull( html );
            assertTrue( html.contains( MARK_ERRORS_DIV ), "the validation error is shown" );
            assertTrue( html.contains( "value=\"" + DESCRIPTION2 + "\"" ), "the description typed is kept" );
            assertEquals( TITLE1, RuleHome.findByPrimaryKey( rule.getId( ) ).getTitle( ), "the rule is not changed" );
        }
        finally
        {
            RuleHome.remove( rule.getId( ) );
        }
    }

    /**
     * A rule created with a redirect URL whose scheme is not http or https shows the creation form again with an error.
     *
     * @throws Exception
     *             if the controller fails
     */
    @Test
    public void testCreateRuleWithInvalidRedirectUrlShowsErrors( ) throws Exception
    {
        MockHttpServletRequest request = new MockHttpServletRequest( );
        request.addParameter( "title", TITLE1 );
        request.addParameter( "external", "true" );
        request.addParameter( "redirecturl", "ftp://example.org/login" );
        request.addParameter( "action", "createRule" );
        request.addParameter( "token", _securityTokenService.getToken( request, "createRule" ) );
        request.setMethod( "POST" );
        AdminUser adminUser = new AdminUser( );
        adminUser.setAccessCode( "admin" );
        AdminAuthenticationService.getInstance( ).registerUser( request, adminUser );
        int nRulesBefore = RuleHome.getIdRulesList( ).size( );

        String html = instance.processController( request, new MockHttpServletResponse( ) );

        assertNotNull( html );
        assertTrue( html.contains( MARK_ERRORS_DIV ), "the validation error is shown" );
        assertEquals( nRulesBefore, RuleHome.getIdRulesList( ).size( ), "no rule is created" );
    }

    /**
     * A rule modified with a protocol-relative back URL shows the modification form again with an error.
     *
     * @throws Exception
     *             if the controller fails
     */
    @Test
    public void testModifyRuleWithInvalidBackUrlShowsErrors( ) throws Exception
    {
        Rule rule = new Rule( );
        rule.setTitle( TITLE1 );
        RuleHome.create( rule );

        try
        {
            MockHttpServletRequest request = new MockHttpServletRequest( );
            request.addParameter( "id", String.valueOf( rule.getId( ) ) );
            request.addParameter( "title", TITLE2 );
            request.addParameter( "external", "true" );
            request.addParameter( "redirecturl", "https://example.org/login?back=$backurl" );
            request.addParameter( "backUrl", "//example.org/" );
            request.addParameter( "action", "modifyRule" );
            request.addParameter( "token", _securityTokenService.getToken( request, "modifyRule" ) );
            request.setMethod( "POST" );
            AdminUser adminUser = new AdminUser( );
            adminUser.setAccessCode( "admin" );
            AdminAuthenticationService.getInstance( ).registerUser( request, adminUser );

            String html = instance.processController( request, new MockHttpServletResponse( ) );

            assertNotNull( html );
            assertTrue( html.contains( MARK_ERRORS_DIV ), "the validation error is shown" );
            assertEquals( TITLE1, RuleHome.findByPrimaryKey( rule.getId( ) ).getTitle( ), "the rule is not changed" );
        }
        finally
        {
            RuleHome.remove( rule.getId( ) );
        }
    }
}
