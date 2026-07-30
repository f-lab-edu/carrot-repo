package jude.carrot.apiserver.web;

import lombok.Getter;

@Getter
public enum WhiteList {
    HEALTH("/health","GET"),
    LOGIN("/api/v1/auth/login","POST");
    private final String url;
    private final String method;

    WhiteList(String url,String method) {
        this.url = url;
        this.method = method;
    }
}
