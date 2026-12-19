package com.copelandos.photos.dto;

/**
 * @param url path to store on the item the photo belongs to, relative to the API host
 */
public record PhotoResponse(String url) {
}
