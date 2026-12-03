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
package fr.paris.lutece.plugins.broadcastproxy.business.providers.mock;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;

import org.apache.commons.lang3.StringUtils;
import org.json.simple.JSONObject;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import fr.paris.lutece.plugins.broadcastproxy.business.Feed;
import fr.paris.lutece.plugins.broadcastproxy.business.IBroadcastProvider;
import fr.paris.lutece.plugins.broadcastproxy.business.Subscription;

/**
 * Mock provider (broadcastproxy.provider=mock): no call to Dolist, the subscriptions of each user are kept in memory,
 * per account, so that the dashboard can be used and tested without the Dolist API
 */
public class MockProvider implements IBroadcastProvider
{
    private static final String DISTRICT_SUBSCRIPTION = "0";
    private static final String DEFAULT_ACCOUNT = "default";

    private final Map<String, Map<String, Set<String>>> _mapSubscriptions = new ConcurrentHashMap<>( );

    /**
     * {@inheritDoc}
     */
    @Override
    public String getName( )
    {
        return "Mock";
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean update( Subscription subscription, String strAccountId ) throws Exception
    {
        Set<String> setSubscriptions = getUserSubscriptions( subscription.getUserId( ), strAccountId );

        if ( subscription.isActive( ) )
        {
            setSubscriptions.add( subscription.getId( ) );
        }
        else
        {
            setSubscriptions.remove( subscription.getId( ) );
        }

        return true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Feed> getFeeds( )
    {
        List<Feed> list = new ArrayList<>( );

        Feed testFeed = new Feed( );
        testFeed.setActive( true );
        testFeed.setName( "EXAMPLE_ONE" );
        testFeed.setId( "ONE" );
        testFeed.setDescription( "Test" );
        testFeed.setType( "TEST" );

        Map<String, String> mapDatas = new HashMap<>( );
        mapDatas.put( "T1", "theme1" );
        mapDatas.put( "T2", "theme2" );
        testFeed.setData( mapDatas );
        list.add( testFeed );

        Feed testFeed2 = new Feed( );
        testFeed2.setActive( false );
        testFeed2.setName( "EXAMPLE_TWO" );
        testFeed2.setId( "TWO" );
        testFeed2.setDescription( "Test" );
        testFeed2.setType( "TEST" );
        list.add( testFeed2 );

        return list;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean updateSubscribtions( String userId, String jsonSubscriptions, String strAccountId ) throws Exception
    {
        JsonNode node = new ObjectMapper( ).readTree( jsonSubscriptions );
        Set<String> setSubscriptions = getUserSubscriptions( userId, strAccountId );
        String strId = node.get( "id" ).asText( );

        if ( Boolean.parseBoolean( node.get( "active" ).asText( ) ) )
        {
            setSubscriptions.add( strId );
        }
        else
        {
            setSubscriptions.remove( strId );
        }

        return true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean updateArrondissementSubscribtions( String userId, String jsonSubscriptions, String strAccountId ) throws Exception
    {
        JsonNode node = new ObjectMapper( ).readTree( jsonSubscriptions );
        Set<String> setSubscriptions = getUserSubscriptions( userId, strAccountId );

        if ( Boolean.parseBoolean( node.get( "active" ).asText( ) ) )
        {
            setSubscriptions.add( DISTRICT_SUBSCRIPTION );
        }
        else
        {
            setSubscriptions.clear( );
        }

        return true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean updateSubscribtions( String userId, List<Subscription> subscriptionsList ) throws Exception
    {
        for ( Subscription subscription : subscriptionsList )
        {
            update( subscription, DEFAULT_ACCOUNT );
        }

        return true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getAllSubscriptionByGroup( String typeSubscription, String strAccountId )
    {
        return "{\"ItemList\":[]}";
    }

    /**
     * {@inheritDoc}
     */
    @SuppressWarnings( "unchecked" )
    @Override
    public List<JSONObject> getUserSubscriptionIds( String strUserId, String strAccountId )
    {
        List<JSONObject> list = new ArrayList<>( );

        for ( String strId : getUserSubscriptions( strUserId, strAccountId ) )
        {
            JSONObject json = new JSONObject( );
            json.put( "id", StringUtils.isNumeric( strId ) ? Integer.valueOf( strId ) : strId );
            list.add( json );
        }

        return list;
    }

    /**
     * The subscriptions of a user on an account
     *
     * @param strUserId
     *            the user
     * @param strAccountId
     *            the account, the default one when empty
     * @return the subscriptions, modifiable
     */
    private Set<String> getUserSubscriptions( String strUserId, String strAccountId )
    {
        String strAccount = ( strAccountId == null || strAccountId.isEmpty( ) ) ? DEFAULT_ACCOUNT : strAccountId;

        return _mapSubscriptions.computeIfAbsent( strAccount, k -> new ConcurrentHashMap<>( ) ).computeIfAbsent( strUserId,
                k -> Collections.synchronizedSet( new TreeSet<>( ) ) );
    }
}
