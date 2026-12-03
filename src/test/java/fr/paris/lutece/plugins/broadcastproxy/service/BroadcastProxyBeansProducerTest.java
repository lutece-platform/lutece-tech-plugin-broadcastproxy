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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import fr.paris.lutece.plugins.broadcastproxy.business.providers.mock.MockProvider;
import fr.paris.lutece.portal.service.site.properties.ILocalizedSitePropertiesGroup;
import fr.paris.lutece.portal.service.site.properties.SitePropertiesGroup;

/**
 * The producer replaces the Spring context of v7
 */
public class BroadcastProxyBeansProducerTest
{
    @Test
    public void testMockProviderSelectedByConfiguration( )
    {
        BroadcastProxyBeansProducer producer = new BroadcastProxyBeansProducer( );

        assertTrue( producer.produceBroadcastProvider( "mock" ) instanceof MockProvider );
        assertTrue( producer.produceBroadcastProvider( " MOCK " ) instanceof MockProvider, "the value is trimmed and case insensitive" );
    }

    @Test
    public void testSitePropertiesGroupKeepsTheV7Keys( )
    {
        ILocalizedSitePropertiesGroup group = new BroadcastProxyBeansProducer( ).produceSitePropertiesGroup( );

        assertEquals( "broadcastproxy.site_property.", ( (SitePropertiesGroup) group ).getDatastoreKeysPrefix( ) );
        assertEquals( "broadcastproxy.site_properties.name", ( (SitePropertiesGroup) group ).getNameKey( ) );
    }
}
