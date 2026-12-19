package com.copelandos.recipes.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.net.InetAddress;
import java.net.UnknownHostException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RecipeImportServiceTest {

    private final RecipeImportService service = new RecipeImportService(new RecipePageParser());

    @ParameterizedTest
    @ValueSource(strings = {
            "127.0.0.1", "0.0.0.0", "10.0.0.1", "172.16.0.1", "192.168.1.1", "169.254.169.254", "100.64.0.1",
            "100.127.255.255", "198.18.0.1", "224.0.0.1", "255.255.255.255",
            "::1", "::", "fe80::1", "fd00::1", "ff02::1", "::ffff:192.168.1.1", "64:ff9b::a00:1", "2002:a00:1::", "2001::1"
    })
    void homeAndSpecialAddressesAreNotPublic(String address) throws UnknownHostException {
        assertThat(RecipeImportService.isPublic(InetAddress.getByName(address))).isFalse();
    }

    @ParameterizedTest
    @ValueSource(strings = {"1.1.1.1", "100.63.0.1", "100.128.0.1", "192.0.2.1", "2606:4700::1111", "2001:4860:4860::8888"})
    void websiteAddressesArePublic(String address) throws UnknownHostException {
        assertThat(RecipeImportService.isPublic(InetAddress.getByName(address))).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "pancakes", "ftp://food.example/a", "file:///etc/passwd", "https://", "https://food.example:8080/",
            "https://user:pass@food.example/", "https://food.example/a b"
    })
    void onlyOrdinaryWebLinksAreAccepted(String url) {
        assertThatThrownBy(() -> service.importFrom(url))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("full link");
    }

    @Test
    void linksIntoTheHomeNetworkAreRefused() {
        for (String url : new String[]{"http://localhost/", "http://192.168.1.1/", "http://[::1]/", "http://2130706433/"}) {
            assertThatThrownBy(() -> service.importFrom(url)).isInstanceOf(IllegalArgumentException.class);
        }
        assertThatThrownBy(() -> service.importFrom("http://127.0.0.1/")).hasMessageContaining("public website");
    }
}
