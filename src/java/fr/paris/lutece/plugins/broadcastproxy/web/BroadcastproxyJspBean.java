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

import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.commons.lang3.StringUtils;
import org.eclipse.microprofile.config.ConfigProvider;

import fr.paris.lutece.plugins.broadcastproxy.business.Feed;
import fr.paris.lutece.plugins.broadcastproxy.business.Subscription;
import fr.paris.lutece.plugins.broadcastproxy.service.BroadcastService;
import fr.paris.lutece.portal.service.util.AppLogService;
import fr.paris.lutece.portal.util.mvc.admin.MVCAdminJspBean;
import fr.paris.lutece.portal.util.mvc.admin.annotations.Controller;
import fr.paris.lutece.portal.util.mvc.commons.annotations.Action;
import fr.paris.lutece.portal.util.mvc.commons.annotations.View;
import fr.paris.lutece.portal.web.cdi.mvc.Models;
import fr.paris.lutece.util.ReferenceList;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Back office test console of the broadcast provider: shows its feeds and updates the subscriptions of a user
 */
@SessionScoped
@Named
@Controller( controllerJsp = "ManageBroadcastProxy.jsp", controllerPath = "jsp/admin/plugins/broadcastproxy/", right = "BROADCASTPROXY_MANAGEMENT", securityTokenEnabled = true )
public class BroadcastproxyJspBean extends MVCAdminJspBean
{
    private static final long serialVersionUID = 1L;

    // Templates
    private static final String TEMPLATE_TEST_BROADCASTPROXY = "/admin/plugins/broadcastproxy/managebroadcastproxy.html";

    // Views & actions
    private static final String VIEW_TEST_BROADCAST = "testBroadCast";
    private static final String ACTION_UPDATE_USER_SUBSCRIPTIONS = "updateUserSubscriptions";

    // Parameters
    private static final String PARAMETER_USER_ID = "user_id";
    private static final String PARAMETER_SUBSCRIPTION_TYPE = "subscription_type";
    private static final String PARAMETER_SUBSCRIBE = "subscribe";
    private static final String PARAMETER_UNSUBSCRIBE = "unsubscribe";

    // Properties
    private static final String PROPERTY_PAGE_TITLE_BROADCASTPROXY = "broadcastproxy.pageTitle";

    private static final String PROPERTY_ACCOUNT_ID = "dolist.CONSTANTE_ACCOUNT_ID";

    // Markers
    private static final String MARK_SUBSCRIPTION_LIST = "subscription_list";
    private static final String MARK_SUBSCRIPTION_TYPE_LIST = "subscription_types";
    private static final String MARK_SUBSCRIPTION_FEED_LIST = "subscription_feeds";
    private static final String MARK_BROADCASTPROXY = "broadcastproxy";
    private static final String MARK_LAST_USER_ID = "last_user_id";
    private static final String MARK_LAST_SUBSCRIPTION_TYPE_ID = "last_subscription_type_id";

    // Messages
    private static final String MSG_ERROR_GET_USER_SUBSCRIPTIONS = "broadcastproxy.message.errorUpdateUserSubscriptions";
    private static final String MSG_SUCCESS_UPDATE_USER_SUBSCRIPTIONS = "broadcastproxy.message.successUpdateUserSubscriptions";
    private static final String MSG_ERROR_SUBSCRIPTION_TYPE = "broadcastproxy.message.errorSubscriptionType";

    @Inject
    private BroadcastService _broadcastService;

    @Inject
    private Models _models;


    private ReferenceList _subscriptionTypes;
    private List<Feed> _subscriptionFeeds;
    private String _currentFeedType;

    /**
     * The test page: the form to choose a user and a feed type, and the feeds of this type
     * 
     * @param request
     *            The HTTP request
     * @return The page
     */
    @View( value = VIEW_TEST_BROADCAST, defaultView = true, securityTokenAction = ACTION_UPDATE_USER_SUBSCRIPTIONS )
    public String getTestBroadCastProxy( HttpServletRequest request )
    {
        initSubscriptionFeeds( );

        String strUserId = request.getParameter( PARAMETER_USER_ID );

        if ( StringUtils.isNotBlank( strUserId ) )
        {
            int nSubscriptionTypeId = getSubscriptionTypeId( request );
            _models.put( MARK_SUBSCRIPTION_LIST, new ArrayList<Subscription>( ) );
            _models.put( MARK_BROADCASTPROXY, _broadcastService.getName( ) );
            _models.put( MARK_LAST_USER_ID, strUserId );
            _models.put( MARK_LAST_SUBSCRIPTION_TYPE_ID, String.valueOf( Math.max( nSubscriptionTypeId, 0 ) ) );
        }

        _models.put( MARK_SUBSCRIPTION_TYPE_LIST, _subscriptionTypes );
        _models.put( MARK_SUBSCRIPTION_FEED_LIST, _subscriptionFeeds );

        return getPage( PROPERTY_PAGE_TITLE_BROADCASTPROXY, TEMPLATE_TEST_BROADCASTPROXY );
    }

    /**
     * Updates the subscriptions of the user: one feed when the form posted the button "subscribe" or "unsubscribe" of a
     * feed, every feed of the type otherwise (the checked ones are subscribed)
     * 
     * @param request
     *            The HTTP request
     * @return The page
     */
    @Action( ACTION_UPDATE_USER_SUBSCRIPTIONS )
    public String doUpdateUserSubscriptions( HttpServletRequest request )
    {
        initSubscriptionFeeds( );

        String strUserId = request.getParameter( PARAMETER_USER_ID );

        if ( StringUtils.isBlank( strUserId ) || getSubscriptionTypeId( request ) < 0 )
        {
            addError( MSG_ERROR_SUBSCRIPTION_TYPE, getLocale( ) );
            return redirectView( request, VIEW_TEST_BROADCAST );
        }

        try
        {
            boolean bResult;
            String strSubscribe = request.getParameter( PARAMETER_SUBSCRIBE );
            String strUnsubscribe = request.getParameter( PARAMETER_UNSUBSCRIBE );

            if ( StringUtils.isNotEmpty( strSubscribe ) || StringUtils.isNotEmpty( strUnsubscribe ) )
            {
                Subscription sub = new Subscription( );
                sub.setId( StringUtils.isNotEmpty( strSubscribe ) ? strSubscribe : strUnsubscribe );
                sub.setActive( StringUtils.isNotEmpty( strSubscribe ) );
                sub.setUserId( strUserId );
                sub.setType( _currentFeedType );
                bResult = _broadcastService.update( sub, ConfigProvider.getConfig( ).getOptionalValue( PROPERTY_ACCOUNT_ID, String.class ).orElse( null ) );
            }
            else
            {
                bResult = _broadcastService.updateSubscribtions( strUserId, buildSubscriptions( request, strUserId ) );
            }

            if ( bResult )
            {
                addInfo( MSG_SUCCESS_UPDATE_USER_SUBSCRIPTIONS, getLocale( ) );
            }
            else
            {
                addError( MSG_ERROR_GET_USER_SUBSCRIPTIONS, getLocale( ) );
            }
        }
        catch( Exception e )
        {
            addError( MSG_ERROR_GET_USER_SUBSCRIPTIONS, getLocale( ) );
            AppLogService.error( "Error while updating the subscriptions of a user", e );
        }

        Map<String, String> mapParameters = new HashMap<>( );
        mapParameters.put( PARAMETER_USER_ID, strUserId );
        mapParameters.put( PARAMETER_SUBSCRIPTION_TYPE, request.getParameter( PARAMETER_SUBSCRIPTION_TYPE ) );

        return redirect( request, VIEW_TEST_BROADCAST, mapParameters );
    }

    /**
     * Builds the subscriptions of the current feed type from the checkboxes of the form
     * 
     * @param request
     *            The HTTP request
     * @param strUserId
     *            the user
     * @return the subscriptions
     */
    private List<Subscription> buildSubscriptions( HttpServletRequest request, String strUserId )
    {
        List<Subscription> subscriptionsList = new ArrayList<>( );

        for ( Feed feed : _subscriptionFeeds )
        {
            if ( feed.getType( ).equals( _currentFeedType ) )
            {
                Subscription sub = new Subscription( );
                sub.setId( feed.getId( ) );
                sub.setActive( false );
                sub.setUserId( strUserId );
                sub.setType( feed.getType( ) );

                if ( feed.getData( ) != null )
                {
                    for ( String data : feed.getData( ).keySet( ) )
                    {
                        sub.addDataItem( data, "0" );
                    }
                }
                subscriptionsList.add( sub );
            }
        }

        Enumeration<String> enumNames = request.getParameterNames( );

        while ( enumNames.hasMoreElements( ) )
        {
            String fieldName = enumNames.nextElement( );

            if ( fieldName.startsWith( "SUB_" + _currentFeedType + "_" ) )
            {
                String feedId = fieldName.substring( _currentFeedType.length( ) + 5 );
                subscriptionsList.stream( ).filter( sub -> sub.getId( ).equals( feedId ) ).forEach( sub -> sub.setActive( true ) );
            }

            if ( fieldName.startsWith( "DATA_" + _currentFeedType + "_" ) )
            {
                String feedIdAndData = fieldName.substring( _currentFeedType.length( ) + 6 );
                int nSeparator = feedIdAndData.indexOf( '_' );

                if ( nSeparator > 0 )
                {
                    // feed id MUST NOT contain underscores
                    String feedId = feedIdAndData.substring( 0, nSeparator );
                    String data = feedIdAndData.substring( nSeparator + 1 );
                    subscriptionsList.stream( ).filter( sub -> sub.getId( ).equals( feedId ) ).forEach( sub -> sub.addDataItem( data, "1" ) );
                }
            }
        }

        return subscriptionsList;
    }

    /**
     * Reads the feed type of the request and makes it the current one
     * 
     * @param request
     *            The HTTP request
     * @return the index of the type, -1 when the parameter is not a known type
     */
    private int getSubscriptionTypeId( HttpServletRequest request )
    {
        String strType = request.getParameter( PARAMETER_SUBSCRIPTION_TYPE );

        if ( StringUtils.isNumeric( strType ) )
        {
            int nType = Integer.parseInt( strType );

            if ( nType < _subscriptionTypes.size( ) )
            {
                _currentFeedType = _subscriptionTypes.get( nType ).getName( );
                return nType;
            }
        }

        return -1;
    }

    /**
     * Loads the feeds of the provider and their types (a provider without feeds gives empty lists)
     */
    private void initSubscriptionFeeds( )
    {
        if ( _subscriptionFeeds == null )
        {
            List<Feed> listFeeds = _broadcastService.getFeeds( );
            _subscriptionFeeds = listFeeds != null ? listFeeds : new ArrayList<>( );
            _subscriptionTypes = new ReferenceList( );

            Set<String> setTypes = new LinkedHashSet<>( );
            _subscriptionFeeds.forEach( feed -> setTypes.add( feed.getType( ) ) );

            int i = 0;

            for ( String feedType : setTypes )
            {
                if ( _currentFeedType == null )
                {
                    _currentFeedType = feedType;
                }
                _subscriptionTypes.addItem( String.valueOf( i++ ), feedType );
            }
        }
    }
}
