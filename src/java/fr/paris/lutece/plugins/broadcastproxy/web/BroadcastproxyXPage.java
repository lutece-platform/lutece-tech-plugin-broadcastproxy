/*
 * Copyright (c) 2002-2023, City of Paris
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
 *
 * License 1.0
 */
package fr.paris.lutece.plugins.broadcastproxy.web;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.json.simple.JSONObject;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import fr.paris.lutece.plugins.broadcastproxy.service.BroadcastCacheService;
import fr.paris.lutece.plugins.broadcastproxy.service.BroadcastService;
import fr.paris.lutece.portal.service.security.ISecurityTokenService;
import fr.paris.lutece.portal.service.security.LuteceUser;
import fr.paris.lutece.portal.service.security.SecurityService;
import fr.paris.lutece.portal.service.util.AppLogService;
import fr.paris.lutece.portal.service.util.AppPropertiesService;
import fr.paris.lutece.portal.util.mvc.commons.annotations.Action;
import fr.paris.lutece.portal.util.mvc.commons.annotations.View;
import fr.paris.lutece.portal.util.mvc.xpage.MVCApplication;
import fr.paris.lutece.portal.util.mvc.xpage.annotations.Controller;
import fr.paris.lutece.portal.web.xpages.XPage;
import fr.paris.lutece.util.json.ErrorJsonResponse;
import fr.paris.lutece.util.json.JsonResponse;
import fr.paris.lutece.util.json.JsonUtil;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpServletRequest;

/**
 * JSON end points of the subscriptions of the dashboard: read the subscriptions of the user (view, GET), update them
 * (action, POST with the security token given by the dashboard component, a new token is returned for the next update)
 */
@RequestScoped
@Named( "broadcastproxy.xpage." + BroadcastproxyXPage.PAGE_BROADCAST_MYDASHBOARD )
@Controller( xpageName = BroadcastproxyXPage.PAGE_BROADCAST_MYDASHBOARD, pageTitleI18nKey = "broadcastproxy.xpage.pageTitle", pagePathI18nKey = "broadcastproxy.xpage.pagePathLabel", securityTokenEnabled = true )
public class BroadcastproxyXPage extends MVCApplication
{
    public static final String PAGE_BROADCAST_MYDASHBOARD = "broadcastproxyMyDashboard";
    public static final String ACTION_UPDATE_USER_SUBSCRIPTIONS = "updateUserSubscriptions";
    public static final String VIEW_GET_USER_SUBSCRIPTIONS = "getUserSubscriptions";

    private static final long serialVersionUID = -4316691400124512414L;

    private static final String PROPERTY_ACCOUNT_ADDROND_PREFIX = "dolist.CONSTANTE_ACCOUNT_ID_";
    private static final String JSON_NODE_ACCOUNT = "account";
    private static final String JSON_RESULT_TOKEN = "token";
    private static final String MESSAGE_NOT_AUTHENTICATED = "User not authentified.";
    private static final String MESSAGE_UNAVAILABLE = "Vos newsletters sont momentanément indisponibles.";
    private static final String MESSAGE_UPDATE_ERROR = "An error occured while updating the subscriptions";
    private static final String MESSAGE_READ_ERROR = "An error occured while receiving the response";

    @Inject
    private BroadcastService _broadcastService;

    @Inject
    private BroadcastCacheService _broadcastCacheService;

    @Inject
    private ISecurityTokenService _securityTokenService;

    @Inject
    @ConfigProperty( name = "broadcastproxy.userInfoKeys.mail" )
    private Optional<String> _strMailUserInfoKey;

    @Inject
    @ConfigProperty( name = "dolist.CONSTANTE_ACCOUNT_ID" )
    private Optional<String> _strAccountId;

    /**
     * Get the mail of the authenticated user
     * 
     * @param request
     *            The HTTP request
     * @return the mail, null if no user is authenticated
     */
    private String getMailUserAuthenticated( HttpServletRequest request )
    {
        if ( !SecurityService.isAuthenticationEnable( ) )
        {
            return null;
        }

        LuteceUser user = SecurityService.getInstance( ).getRegisteredUser( request );

        if ( user == null )
        {
            return null;
        }

        String userMail = user.getEmail( );

        if ( StringUtils.isBlank( userMail ) )
        {
            if ( _strMailUserInfoKey.isPresent( ) && !StringUtils.isBlank( _strMailUserInfoKey.get( ) ) )
            {
                userMail = user.getUserInfo( _strMailUserInfoKey.get( ) );
            }
        }

        return userMail;
    }

    /**
     * Returns the subscriptions of the user (JSON): the newsletters of the main account and, for each district account,
     * whether the user subscribed to it
     * 
     * @param request
     *            The HTTP request
     * @return the JSON response
     */
    @SuppressWarnings( "unchecked" )
    @View( value = VIEW_GET_USER_SUBSCRIPTIONS, defaultView = true )
    public XPage getUserSubscriptions( HttpServletRequest request )
    {
        String mailUser = getMailUserAuthenticated( request );

        if ( StringUtils.isBlank( mailUser ) )
        {
            return responseJSON( JsonUtil.buildJsonResponse( new ErrorJsonResponse( MESSAGE_NOT_AUTHENTICATED ) ) );
        }

        String strUserSubscriptionIds = _broadcastCacheService.getUserSubscriptionIds( mailUser );

        try
        {
            if ( StringUtils.isEmpty( strUserSubscriptionIds ) )
            {
                List<JSONObject> listUserSubscriptionIds = new ArrayList<>( );
                JSONObject newsletters = new JSONObject( );
                newsletters.put( "newsletters", _broadcastService.getUserSubscriptionIds( mailUser, _strAccountId.orElse( null ) ) );
                listUserSubscriptionIds.add( newsletters );
                loadUserArrondissementSubscription( mailUser, listUserSubscriptionIds );
                strUserSubscriptionIds = listUserSubscriptionIds.toString( );

                if ( StringUtils.isEmpty( strUserSubscriptionIds ) )
                {
                    return responseJSON( JsonUtil.buildJsonResponse( new ErrorJsonResponse( MESSAGE_UNAVAILABLE ) ) );
                }

                _broadcastCacheService.addUserSubscription( mailUser, strUserSubscriptionIds );
            }
        }
        catch( Exception e )
        {
            AppLogService.error( "An error occured while reading the subscriptions of a user", e );
            return responseJSON( JsonUtil.buildJsonResponse( new ErrorJsonResponse( MESSAGE_UNAVAILABLE ) ) );
        }

        return responseJSON( JsonUtil.buildJsonResponse( new JsonResponse( strUserSubscriptionIds ) ) );
    }

    /**
     * Adds to the list, for each district account configured, whether the user subscribed to it
     * 
     * @param mailUser
     *            the mail of the user
     * @param listUserSubscriptionIds
     *            the list to complete
     */
    @SuppressWarnings( "unchecked" )
    private void loadUserArrondissementSubscription( String mailUser, List<JSONObject> listUserSubscriptionIds )
    {
        List<String> listAccountIds = AppPropertiesService.getKeys( PROPERTY_ACCOUNT_ADDROND_PREFIX );
        List<JSONObject> jsonArrondissementList = new ArrayList<>( );

        for ( String strAccountKey : listAccountIds )
        {
            String strAccountId = AppPropertiesService.getProperty( strAccountKey );

            if ( StringUtils.isNotEmpty( strAccountId ) )
            {
                List<JSONObject> listUserSubscriptionArrond = _broadcastService.getUserSubscriptionIds( mailUser, strAccountId );
                JSONObject jsonArrondissement = new JSONObject( );
                jsonArrondissement.put( "name", strAccountKey.replace( PROPERTY_ACCOUNT_ADDROND_PREFIX, StringUtils.EMPTY ) );
                jsonArrondissement.put( "subscription", CollectionUtils.isNotEmpty( listUserSubscriptionArrond ) );
                jsonArrondissementList.add( jsonArrondissement );
            }
        }

        JSONObject arrondissements = new JSONObject( );
        arrondissements.put( "arrondissements", jsonArrondissementList );
        listUserSubscriptionIds.add( arrondissements );
    }

    /**
     * Updates a subscription of the user from the JSON body ({"id", "active", "account"}). The security token is checked
     * by the core (parameter _csrftoken); the response carries the token of the next update.
     * 
     * @param request
     *            The HTTP request
     * @return the JSON response
     */
    @Action( ACTION_UPDATE_USER_SUBSCRIPTIONS )
    public XPage doUpdateUserSubscriptions( HttpServletRequest request )
    {
        String mailUser = getMailUserAuthenticated( request );

        if ( StringUtils.isBlank( mailUser ) )
        {
            return responseJSON( JsonUtil.buildJsonResponse( new ErrorJsonResponse( MESSAGE_NOT_AUTHENTICATED ) ) );
        }

        StringBuilder sb = new StringBuilder( );

        try ( BufferedReader reader = request.getReader( ) )
        {
            String line;

            while ( ( line = reader.readLine( ) ) != null )
            {
                sb.append( line );
            }
        }
        catch( IOException e )
        {
            return responseJSON( JsonUtil.buildJsonResponse( new ErrorJsonResponse( MESSAGE_READ_ERROR ) ) );
        }

        boolean bUpdated = updateSubscriptions( sb.toString( ), mailUser );
        _broadcastCacheService.removeUserSubscription( mailUser );

        if ( !bUpdated )
        {
            return responseJSON( JsonUtil.buildJsonResponse( new ErrorJsonResponse( MESSAGE_UPDATE_ERROR ) ) );
        }

        String strNextToken = _securityTokenService.getToken( request, ACTION_UPDATE_USER_SUBSCRIPTIONS );

        return responseJSON( JsonUtil.buildJsonResponse( new JsonResponse( Map.of( JSON_RESULT_TOKEN, strNextToken ) ) ) );
    }

    /**
     * Sends the update to the provider, on the main account or on a district account
     * 
     * @param jsonResponse
     *            the JSON body
     * @param userId
     *            the mail of the user
     * @return true if the provider accepted the update
     */
    private boolean updateSubscriptions( String jsonResponse, String userId )
    {
        try
        {
            JsonNode jsonNodes = new ObjectMapper( ).readTree( jsonResponse );
            JsonNode accountNode = jsonNodes.get( JSON_NODE_ACCOUNT );
            String strAccount = accountNode != null ? accountNode.asText( ) : StringUtils.EMPTY;

            if ( StringUtils.isNotEmpty( strAccount ) && !strAccount.equals( "default" ) )
            {
                String strAccountId = AppPropertiesService.getProperty( PROPERTY_ACCOUNT_ADDROND_PREFIX + strAccount );

                if ( StringUtils.isEmpty( strAccountId ) )
                {
                    AppLogService.error( "Unknown district account : {}", strAccount );
                    return false;
                }

                return _broadcastService.updateArrondissementSubscribtions( userId, jsonResponse, strAccountId );
            }

            return _broadcastService.updateSubscribtions( userId, jsonResponse, _strAccountId.orElse( null ) );
        }
        catch( Exception e )
        {
            AppLogService.error( "An error occured while updating subscriptions : {}", e.getMessage( ), e );
            return false;
        }
    }
}
