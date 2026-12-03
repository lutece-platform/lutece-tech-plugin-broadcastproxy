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
 *
 * License 1.0
 */
package fr.paris.lutece.plugins.broadcastproxy.service;

import org.eclipse.microprofile.config.inject.ConfigProperty;

import fr.paris.lutece.plugins.broadcastproxy.business.IBroadcastProvider;
import fr.paris.lutece.plugins.broadcastproxy.business.providers.dolist.DolistProvider;
import fr.paris.lutece.plugins.broadcastproxy.business.providers.mock.MockProvider;
import fr.paris.lutece.portal.service.site.properties.ILocalizedSitePropertiesGroup;
import fr.paris.lutece.portal.service.site.properties.SitePropertiesGroup;
import fr.paris.lutece.portal.service.fileimage.FileImagePublicService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.Initialized;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Named;
import jakarta.servlet.ServletContext;

/**
 * CDI producer of the beans the Spring context of the plugin declared in v7
 */
@ApplicationScoped
public class BroadcastProxyBeansProducer
{
    public static final String BEAN_BROADCAST_PROVIDER = "broadcastproxy.provider";
    public static final String BEAN_SITE_PROPERTIES_GROUP = "broadcastproxy.sitePropertiesGroup";

    /** Value of broadcastproxy.provider selecting the mock provider (no call to Dolist) */
    public static final String PROVIDER_MOCK = "mock";

    /**
     * Produces the broadcast provider: Dolist by default, the mock provider when broadcastproxy.provider=mock
     *
     * @param strProvider
     *            the provider to use
     * @return the provider
     */
    @Produces
    @ApplicationScoped
    @Named( BEAN_BROADCAST_PROVIDER )
    public IBroadcastProvider produceBroadcastProvider( @ConfigProperty( name = "broadcastproxy.provider", defaultValue = "dolist" ) String strProvider )
    {
        if ( PROVIDER_MOCK.equalsIgnoreCase( strProvider.trim( ) ) )
        {
            return new MockProvider( );
        }
        return new DolistProvider( );
    }

    /**
     * Produces the group of site properties of the plugin
     *
     * @return the group
     */
    @Produces
    @ApplicationScoped
    @Named( BEAN_SITE_PROPERTIES_GROUP )
    public ILocalizedSitePropertiesGroup produceSitePropertiesGroup( )
    {
        SitePropertiesGroup group = new SitePropertiesGroup( );
        group.setNameKey( "broadcastproxy.site_properties.name" );
        group.setDescriptionKey( "broadcastproxy.site_properties.description" );
        group.setKeysPrefix( "broadcastproxy.site_property." );
        return group;
    }

    /**
     * Registers the public image provider at startup: the pictograms of the subscriptions are served by
     * image?resource_type=public_image_resource, and the core does not register this provider by itself in v8
     *
     * @param context
     *            the servlet context
     * @param fileImagePublicService
     *            the public image provider
     */
    public void registerPublicImageProvider( @Observes @Initialized( ApplicationScoped.class ) ServletContext context,
            FileImagePublicService fileImagePublicService )
    {
        fileImagePublicService.register( );
    }
}
