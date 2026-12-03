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

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;

import fr.paris.lutece.plugins.broadcastproxy.business.SubscriptionLink;
import fr.paris.lutece.plugins.broadcastproxy.business.SubscriptionLinkHome;
import fr.paris.lutece.portal.service.file.IFileStoreServiceProvider;
import fr.paris.lutece.portal.service.file.FileServiceException;
import fr.paris.lutece.portal.service.file.implementation.DefaultFileStoreServiceProviderProducer;
import fr.paris.lutece.portal.service.fileimage.FileImagePublicService;
import fr.paris.lutece.portal.service.message.AdminMessage;
import fr.paris.lutece.portal.service.message.AdminMessageService;
import fr.paris.lutece.portal.service.upload.MultipartItem;
import fr.paris.lutece.portal.service.util.AppLogService;
import fr.paris.lutece.portal.util.mvc.admin.MVCAdminJspBean;
import fr.paris.lutece.portal.util.mvc.admin.annotations.Controller;
import fr.paris.lutece.portal.util.mvc.commons.annotations.Action;
import fr.paris.lutece.portal.util.mvc.commons.annotations.View;
import fr.paris.lutece.portal.web.cdi.mvc.Models;
import fr.paris.lutece.portal.web.upload.MultipartHttpServletRequest;
import fr.paris.lutece.portal.web.util.IPager;
import fr.paris.lutece.portal.web.util.Pager;
import fr.paris.lutece.util.url.UrlItem;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpServletRequest;

/**
 * This class provides the user interface to manage SubscriptionLink features ( manage, create, modify, remove )
 */
@SessionScoped
@Named
@Controller( controllerJsp = "ManageSubscriptionLinks.jsp", controllerPath = "jsp/admin/plugins/broadcastproxy/", right = SubscriptionLinkJspBean.RIGHT_MANAGESUBSCRIPTION, securityTokenEnabled = true )
public class SubscriptionLinkJspBean extends MVCAdminJspBean
{
    // Rights
    public static final String RIGHT_MANAGESUBSCRIPTION = "BROADCASTPROXY_MANAGEMENT_NEWSLETTERS";

    private static final long serialVersionUID = 1L;

    // Templates
    private static final String TEMPLATE_MANAGE_SUBSCRIPTIONLINKS = "/admin/plugins/broadcastproxy/manage_subscriptionlinks.html";
    private static final String TEMPLATE_CREATE_SUBSCRIPTIONLINK = "/admin/plugins/broadcastproxy/create_subscriptionlink.html";
    private static final String TEMPLATE_MODIFY_SUBSCRIPTIONLINK = "/admin/plugins/broadcastproxy/modify_subscriptionlink.html";

    // Parameters
    private static final String PARAMETER_ID_SUBSCRIPTIONLINK = "id";
    private static final String PARAMETER_PICTOGRAMME = "pictogramme";
    private static final String PARAMETER_DELETE_PICTOGRAMME = "delete_pictogramme";

    // Properties for page titles
    private static final String PROPERTY_PAGE_TITLE_MANAGE_SUBSCRIPTIONLINKS = "broadcastproxy.manage_subscriptionlinks.pageTitle";
    private static final String PROPERTY_PAGE_TITLE_MODIFY_SUBSCRIPTIONLINK = "broadcastproxy.modify_subscriptionlink.pageTitle";
    private static final String PROPERTY_PAGE_TITLE_CREATE_SUBSCRIPTIONLINK = "broadcastproxy.create_subscriptionlink.pageTitle";
    private static final String PROPERTY_DEFAULT_LIST_ITEM_PER_PAGE = "broadcastproxy.listItems.itemsPerPage";

    // Markers
    private static final String MARK_SUBSCRIPTIONLINK_LIST = "subscriptionlink_list";
    private static final String MARK_SUBSCRIPTIONLINK = "subscriptionlink";

    private static final String JSP_MANAGE_SUBSCRIPTIONLINKS = "jsp/admin/plugins/broadcastproxy/ManageSubscriptionLinks.jsp";

    // Properties
    private static final String MESSAGE_CONFIRM_REMOVE_SUBSCRIPTIONLINK = "broadcastproxy.message.confirmRemoveSubscriptionLink";
    private static final String MESSAGE_ERROR_SUBSCRIPTIONLINK_NOT_FOUND = "broadcastproxy.message.error.subscriptionLinkNotFound";

    // Validations
    private static final String VALIDATION_ATTRIBUTES_PREFIX = "broadcastproxy.model.entity.subscriptionlink.attribute.";

    // Views
    private static final String VIEW_MANAGE_SUBSCRIPTIONLINKS = "manageSubscriptionLinks";
    private static final String VIEW_CREATE_SUBSCRIPTIONLINK = "createSubscriptionLink";
    private static final String VIEW_MODIFY_SUBSCRIPTIONLINK = "modifySubscriptionLink";
    private static final String VIEW_CONFIRM_REMOVE_SUBSCRIPTIONLINK = "confirmRemoveSubscriptionLink";

    // Actions
    private static final String ACTION_CREATE_SUBSCRIPTIONLINK = "createSubscriptionLink";
    private static final String ACTION_MODIFY_SUBSCRIPTIONLINK = "modifySubscriptionLink";
    private static final String ACTION_REMOVE_SUBSCRIPTIONLINK = "removeSubscriptionLink";

    // Infos
    private static final String INFO_SUBSCRIPTIONLINK_CREATED = "broadcastproxy.info.subscriptionlink.created";
    private static final String INFO_SUBSCRIPTIONLINK_UPDATED = "broadcastproxy.info.subscriptionlink.updated";
    private static final String INFO_SUBSCRIPTIONLINK_REMOVED = "broadcastproxy.info.subscriptionlink.removed";
    private static final String WARNING_SUBSCRIPTIONLINK_ENABLED = "broadcastproxy.warning.subscriptionlink.enabled";

    @Inject
    private Models _models;

    @Inject
    private FileImagePublicService _fileImagePublicService;

    /**
     * The store FileImagePublicService saves the pictograms in. The provider only reads and removes the files that have
     * its name as origin (core 8.1): the default database provider does not remove a pictogram.
     */
    @Inject
    @Named( DefaultFileStoreServiceProviderProducer.PUBLIC_IMAGE_PROVIDER_NAME )
    private IFileStoreServiceProvider _fileStoreProvider;

    @Inject
    @Pager( listBookmark = MARK_SUBSCRIPTIONLINK_LIST, defaultItemsPerPage = PROPERTY_DEFAULT_LIST_ITEM_PER_PAGE, baseUrl = JSP_MANAGE_SUBSCRIPTIONLINKS )
    private IPager<Integer, SubscriptionLink> _pager;

    // Session variable to store working values
    private SubscriptionLink _subscriptionlink;

    /**
     * Build the Manage View
     * 
     * @param request
     *            The HTTP request
     * @return The page
     */
    @View( value = VIEW_MANAGE_SUBSCRIPTIONLINKS, defaultView = true )
    public String getManageSubscriptionLinks( HttpServletRequest request )
    {
        _subscriptionlink = null;

        _pager.withIdList( SubscriptionLinkHome.getIdSubscriptionLinksList( ) ).populateModels( request, _models, SubscriptionLinkJspBean::getItemsFromIds,
                getLocale( ) );

        if ( SubscriptionLinkHome.existDisabledNewsletter( ) )
        {
            addWarning( WARNING_SUBSCRIPTIONLINK_ENABLED, getLocale( ) );
        }

        return getPage( PROPERTY_PAGE_TITLE_MANAGE_SUBSCRIPTIONLINKS, TEMPLATE_MANAGE_SUBSCRIPTIONLINKS );
    }

    /**
     * Get Items from Ids list, in the order of the list
     * 
     * @param listIds
     *            the ids of the page
     * @return the populated list of items corresponding to the id List
     */
    private static List<SubscriptionLink> getItemsFromIds( List<Integer> listIds )
    {
        return SubscriptionLinkHome.getSubscriptionLinksListByIds( listIds ).stream( )
                .sorted( Comparator.comparingInt( link -> listIds.indexOf( link.getId( ) ) ) ).collect( Collectors.toList( ) );
    }

    /**
     * Returns the form to create a subscriptionlink
     *
     * @param request
     *            The Http request
     * @return the html code of the subscriptionlink form
     */
    @View( VIEW_CREATE_SUBSCRIPTIONLINK )
    public String getCreateSubscriptionLink( HttpServletRequest request )
    {
        _subscriptionlink = ( _subscriptionlink != null ) ? _subscriptionlink : new SubscriptionLink( );
        _models.put( MARK_SUBSCRIPTIONLINK, _subscriptionlink );

        return getPage( PROPERTY_PAGE_TITLE_CREATE_SUBSCRIPTIONLINK, TEMPLATE_CREATE_SUBSCRIPTIONLINK );
    }

    /**
     * Process the data capture form of a new subscriptionlink
     *
     * @param request
     *            The Http Request
     * @return The Jsp URL of the process result
     */
    @Action( ACTION_CREATE_SUBSCRIPTIONLINK )
    public String doCreateSubscriptionLink( HttpServletRequest request )
    {
        if ( _subscriptionlink == null )
        {
            // session expired, or the action was posted without its form
            return redirectView( request, VIEW_MANAGE_SUBSCRIPTIONLINKS );
        }

        populate( _subscriptionlink, request, getLocale( ) );

        // Check constraints
        if ( !validateBean( _subscriptionlink, VALIDATION_ATTRIBUTES_PREFIX ) )
        {
            return redirectView( request, VIEW_CREATE_SUBSCRIPTIONLINK );
        }

        MultipartItem pictogramme = getUploadedPictogramme( request );
        _subscriptionlink.setPictogramme( pictogramme != null ? _fileImagePublicService.addImageResource( pictogramme ) : StringUtils.EMPTY );

        SubscriptionLinkHome.create( _subscriptionlink );
        addInfo( INFO_SUBSCRIPTIONLINK_CREATED, getLocale( ) );

        return redirectView( request, VIEW_MANAGE_SUBSCRIPTIONLINKS );
    }

    /**
     * Manages the removal form of a subscriptionlink whose identifier is in the http request
     *
     * @param request
     *            The Http request
     * @return the html code to confirm
     */
    @View( value = VIEW_CONFIRM_REMOVE_SUBSCRIPTIONLINK, securityTokenAction = ACTION_REMOVE_SUBSCRIPTIONLINK )
    public String getConfirmRemoveSubscriptionLink( HttpServletRequest request )
    {
        Optional<SubscriptionLink> subscriptionLink = findSubscriptionLink( request );

        if ( subscriptionLink.isEmpty( ) )
        {
            return redirect( request, AdminMessageService.getMessageUrl( request, MESSAGE_ERROR_SUBSCRIPTIONLINK_NOT_FOUND, AdminMessage.TYPE_STOP ) );
        }

        UrlItem url = new UrlItem( getActionUrl( ACTION_REMOVE_SUBSCRIPTIONLINK ) );
        url.addParameter( PARAMETER_ID_SUBSCRIPTIONLINK, subscriptionLink.get( ).getId( ) );

        String strMessageUrl = AdminMessageService.getMessageUrl( request, MESSAGE_CONFIRM_REMOVE_SUBSCRIPTIONLINK, url.getUrl( ),
                AdminMessage.TYPE_CONFIRMATION );

        return redirect( request, strMessageUrl );
    }

    /**
     * Handles the removal form of a subscriptionlink
     *
     * @param request
     *            The Http request
     * @return the jsp URL to display the form to manage subscriptionlinks
     */
    @Action( ACTION_REMOVE_SUBSCRIPTIONLINK )
    public String doRemoveSubscriptionLink( HttpServletRequest request )
    {
        Optional<SubscriptionLink> subscriptionLink = findSubscriptionLink( request );

        if ( subscriptionLink.isEmpty( ) )
        {
            return redirect( request, AdminMessageService.getMessageUrl( request, MESSAGE_ERROR_SUBSCRIPTIONLINK_NOT_FOUND, AdminMessage.TYPE_STOP ) );
        }

        deletePictogramme( subscriptionLink.get( ).getPictogramme( ) );
        SubscriptionLinkHome.remove( subscriptionLink.get( ).getId( ) );
        _subscriptionlink = null;
        addInfo( INFO_SUBSCRIPTIONLINK_REMOVED, getLocale( ) );

        return redirectView( request, VIEW_MANAGE_SUBSCRIPTIONLINKS );
    }

    /**
     * Returns the form to update info about a subscriptionlink
     *
     * @param request
     *            The Http request
     * @return The HTML form to update info
     */
    @View( VIEW_MODIFY_SUBSCRIPTIONLINK )
    public String getModifySubscriptionLink( HttpServletRequest request )
    {
        int nId = NumberUtils.toInt( request.getParameter( PARAMETER_ID_SUBSCRIPTIONLINK ), -1 );

        if ( _subscriptionlink == null || ( _subscriptionlink.getId( ) != nId ) )
        {
            Optional<SubscriptionLink> subscriptionLink = SubscriptionLinkHome.findByPrimaryKey( nId );

            if ( subscriptionLink.isEmpty( ) )
            {
                return redirect( request, AdminMessageService.getMessageUrl( request, MESSAGE_ERROR_SUBSCRIPTIONLINK_NOT_FOUND, AdminMessage.TYPE_STOP ) );
            }
            _subscriptionlink = subscriptionLink.get( );
        }

        _models.put( MARK_SUBSCRIPTIONLINK, _subscriptionlink );

        return getPage( PROPERTY_PAGE_TITLE_MODIFY_SUBSCRIPTIONLINK, TEMPLATE_MODIFY_SUBSCRIPTIONLINK );
    }

    /**
     * Process the change form of a subscriptionlink
     *
     * @param request
     *            The Http request
     * @return The Jsp URL of the process result
     */
    @Action( ACTION_MODIFY_SUBSCRIPTIONLINK )
    public String doModifySubscriptionLink( HttpServletRequest request )
    {
        if ( _subscriptionlink == null )
        {
            // session expired, or the action was posted without its form
            return redirectView( request, VIEW_MANAGE_SUBSCRIPTIONLINKS );
        }

        String strCurrentPictogramme = _subscriptionlink.getPictogramme( );
        populate( _subscriptionlink, request, getLocale( ) );
        // the pictogramme is a file, never a text field of the form
        _subscriptionlink.setPictogramme( strCurrentPictogramme );

        // Check constraints
        if ( !validateBean( _subscriptionlink, VALIDATION_ATTRIBUTES_PREFIX ) )
        {
            return redirect( request, VIEW_MODIFY_SUBSCRIPTIONLINK, PARAMETER_ID_SUBSCRIPTIONLINK, _subscriptionlink.getId( ) );
        }

        if ( request.getParameter( PARAMETER_DELETE_PICTOGRAMME ) != null )
        {
            deletePictogramme( _subscriptionlink.getPictogramme( ) );
            _subscriptionlink.setPictogramme( StringUtils.EMPTY );
        }

        MultipartItem pictogramme = getUploadedPictogramme( request );

        if ( pictogramme != null )
        {
            deletePictogramme( _subscriptionlink.getPictogramme( ) );
            _subscriptionlink.setPictogramme( _fileImagePublicService.addImageResource( pictogramme ) );
        }

        SubscriptionLinkHome.update( _subscriptionlink );
        addInfo( INFO_SUBSCRIPTIONLINK_UPDATED, getLocale( ) );

        return redirectView( request, VIEW_MANAGE_SUBSCRIPTIONLINKS );
    }

    /**
     * The subscription link whose id is in the request
     *
     * @param request
     *            The Http request
     * @return the subscription link, empty when the id is missing or unknown
     */
    private Optional<SubscriptionLink> findSubscriptionLink( HttpServletRequest request )
    {
        int nId = NumberUtils.toInt( request.getParameter( PARAMETER_ID_SUBSCRIPTIONLINK ), -1 );

        return nId < 0 ? Optional.empty( ) : SubscriptionLinkHome.findByPrimaryKey( nId );
    }

    /**
     * The pictogramme uploaded with the form
     *
     * @param request
     *            The Http request
     * @return the file, null when none was uploaded
     */
    private MultipartItem getUploadedPictogramme( HttpServletRequest request )
    {
        if ( request instanceof MultipartHttpServletRequest multipartRequest )
        {
            MultipartItem item = multipartRequest.getFile( PARAMETER_PICTOGRAMME );

            if ( item != null && item.getSize( ) > 0 )
            {
                return item;
            }
        }

        return null;
    }

    /**
     * Deletes a pictogramme from the file store
     *
     * @param strPictogramme
     *            the id of the file, nothing is done when it is not a file id
     */
    private void deletePictogramme( String strPictogramme )
    {
        if ( StringUtils.isNumeric( strPictogramme ) )
        {
            try
            {
                _fileStoreProvider.delete( strPictogramme );
            }
            catch( FileServiceException e )
            {
                AppLogService.error( "Unable to delete the pictogramme {}", strPictogramme, e );
            }
        }
    }
}
