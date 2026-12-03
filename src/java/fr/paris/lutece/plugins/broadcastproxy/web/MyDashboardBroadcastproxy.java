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

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import fr.paris.lutece.plugins.broadcastproxy.business.SubscriptionLinkHome;
import fr.paris.lutece.plugins.broadcastproxy.service.BroadcastService;
import fr.paris.lutece.plugins.mydashboard.service.MyDashboardComponent;
import fr.paris.lutece.portal.service.i18n.I18nService;
import fr.paris.lutece.portal.service.security.ISecurityTokenService;
import fr.paris.lutece.portal.service.security.LuteceUser;
import fr.paris.lutece.portal.service.security.SecurityService;
import fr.paris.lutece.portal.service.template.AppTemplateService;
import fr.paris.lutece.portal.web.l10n.LocaleService;
import fr.paris.lutece.util.html.HtmlTemplate;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Dashboard component listing the newsletters and alerts the user can subscribe to
 */
@ApplicationScoped
@Named( MyDashboardBroadcastproxy.MYDASHBOARD_BROADCASTPROXY_ID )
public class MyDashboardBroadcastproxy extends MyDashboardComponent
{
    /** Id of the component, kept from v7 (the users' dashboard configuration refers to it) */
    public static final String MYDASHBOARD_BROADCASTPROXY_ID = "broadcastproxy.myDashboard";

    /** Mark of the token the page sends with each update of the subscriptions */
    public static final String MARK_UPDATE_TOKEN = "update_subscriptions_token";

    private static final long serialVersionUID = 1L;
    private static final String PROPERTY_MYDASHBOARD_DESCRIPTION = "broadcastproxy.component.broadcastproxy.description";
    private static final String MARK_BROADCASTPROXY = "broadcastproxy";
    private static final String MARK_LUTECE_USER = "user";
    private static final String MARK_LIST_SUBSCRIPTIONS = "listSubscriptions";
    private static final String TEMPLATE_DASHBOARD = "skin/plugins/mydashboard/modules/broadcastproxy/broadcastproxy_mydashboard.html";

    @Inject
    private transient BroadcastService _broadcastService;

    @Inject
    private transient ISecurityTokenService _securityTokenService;

    /**
     * {@inheritDoc}
     */
    @Override
    public String getDashboardData( HttpServletRequest request )
    {
        Map<String, Object> model = new HashMap<>( );
        LuteceUser luteceUser = SecurityService.isAuthenticationEnable( ) ? SecurityService.getInstance( ).getRegisteredUser( request ) : null;

        if ( luteceUser != null )
        {
            model.put( MARK_LUTECE_USER, luteceUser );
            model.put( MARK_BROADCASTPROXY, _broadcastService.getName( ) );
            model.put( MARK_LIST_SUBSCRIPTIONS, SubscriptionLinkHome.getSubscriptionLinksList( ) );
            model.put( MARK_UPDATE_TOKEN, _securityTokenService.getToken( request, BroadcastproxyXPage.ACTION_UPDATE_USER_SUBSCRIPTIONS ) );
        }

        HtmlTemplate t = AppTemplateService.getTemplate( TEMPLATE_DASHBOARD, LocaleService.getUserSelectedLocale( request ), model );

        return t.getHtml( );
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getComponentId( )
    {
        return MYDASHBOARD_BROADCASTPROXY_ID;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getComponentDescription( Locale locale )
    {
        return I18nService.getLocalizedString( PROPERTY_MYDASHBOARD_DESCRIPTION, locale );
    }
}
