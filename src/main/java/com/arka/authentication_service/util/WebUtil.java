package com.arka.authentication_service.util;

import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

public class WebUtil {

    public static URI buildLocation(String basePath, UUID id) {
        return ServletUriComponentsBuilder
                .fromCurrentContextPath()
                .path(basePath + "/{id}")
                .buildAndExpand(id)
                .toUri();
    }

    public static String getDomainUrl(){
        return ServletUriComponentsBuilder
                .fromCurrentContextPath()
                .scheme("https")
                .toUriString();
    }
}
