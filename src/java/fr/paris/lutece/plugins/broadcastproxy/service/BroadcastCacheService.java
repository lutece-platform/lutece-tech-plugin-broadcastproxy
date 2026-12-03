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
package fr.paris.lutece.plugins.broadcastproxy.service;

import org.apache.commons.lang3.StringUtils;

import fr.paris.lutece.portal.service.cache.AbstractCacheableService;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * 
 * BroadcastCacheService : keeps the subscriptions of a user, read from the broadcast provider
 *
 */
@ApplicationScoped
public class BroadcastCacheService extends AbstractCacheableService<String, String>
{
    private static final String SERVICE_NAME = "broadcastCacheService";

    /**
     * Initialize the cache
     */
    @PostConstruct
    public void init( )
    {
        initCache( SERVICE_NAME, String.class, String.class );
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getName( )
    {
        return SERVICE_NAME;
    }

    /**
     * Add the subscriptions of a user in the cache
     * 
     * @param strUserId
     *            the user id
     * @param strListSubscriptionIds
     *            the subscriptions of the user
     */
    public void addUserSubscription( String strUserId, String strListSubscriptionIds )
    {
        if ( isCacheEnable( ) && StringUtils.isNotEmpty( strListSubscriptionIds ) && getUserSubscriptionIds( strUserId ) == null )
        {
            put( getCacheKey( strUserId ), strListSubscriptionIds );
        }
    }

    /**
     * Remove the subscriptions of a user from the cache
     * 
     * @param strUserId
     *            the user id
     */
    public void removeUserSubscription( String strUserId )
    {
        if ( isCacheEnable( ) )
        {
            remove( getCacheKey( strUserId ) );
        }
    }

    /**
     * Get the subscriptions of a user from the cache
     * 
     * @param strUserId
     *            the user id
     * @return the subscriptions, null if they are not in the cache
     */
    public String getUserSubscriptionIds( String strUserId )
    {
        return isCacheEnable( ) ? get( getCacheKey( strUserId ) ) : null;
    }

    /**
     * Build the cache key of a user
     * 
     * @param strUserId
     *            the user id
     * @return the key
     */
    private String getCacheKey( String strUserId )
    {
        return "[subscription_user:" + strUserId + "]";
    }
}
