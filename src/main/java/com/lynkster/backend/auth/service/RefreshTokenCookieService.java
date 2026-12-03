package com.lynkster.backend.auth.service;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;


@Component
public class RefreshTokenCookieService {

    private static final String REFRESH_TOKEN_COOKIE_NAME = "refreshToken";

    @Value("${app.useSecureCookie}")
    private boolean useSecureCookie;

    @Value("${auth.token.refreshExpirationInMils}")
    private long refreshTokenExpirationTime;

    @Value("${app.cookie.sameSite}")
    private String sameSite;

    @Value("${app.cookie.path}")
    private String cookiePath;

    /**
     * Adds a refresh token cookie to the HTTP response
     */
    public void addRefreshTokenCookie(HttpServletResponse response, String refreshToken) {

        Cookie cookie = new Cookie(REFRESH_TOKEN_COOKIE_NAME, refreshToken);

        // Configure the refresh token cookie
        cookie.setHttpOnly(true);
        cookie.setSecure(useSecureCookie);
        cookie.setPath(cookiePath);
        cookie.setAttribute("SameSite", sameSite);
        cookie.setMaxAge((int) (refreshTokenExpirationTime / 1000));

        // Add the cookie to the HTTP response
        response.addCookie(cookie);
    }

    /**
     * Extracts the refresh token from the HTTP request cookies
     */
    public String getRefreshTokenFromCookies(HttpServletRequest request) {

        // If there are no cookies in the request, return null
        if (request.getCookies() == null) {
            return null;
        }

        // Iterate through the cookies in the request
        for (Cookie cookie : request.getCookies()) {

            // Check if this cookie is the refresh token cookie
            if (REFRESH_TOKEN_COOKIE_NAME.equals(cookie.getName())) {

                // Return the refresh token value
                return cookie.getValue();
            }
        }

        return null;
    }

    /**
     * Removes the refresh token cookie from the browser
     */
    public void removeRefreshTokenCookie(HttpServletResponse response) {

        Cookie cookie = new Cookie(REFRESH_TOKEN_COOKIE_NAME, "");

        // Configure the cookie with the same attributes
        cookie.setHttpOnly(true);
        cookie.setSecure(useSecureCookie);
        cookie.setPath(cookiePath);
        cookie.setAttribute("SameSite", sameSite);

        // Expire the cookie immediately
        cookie.setMaxAge(0);

        // Add the expired cookie to the HTTP response
        response.addCookie(cookie);
    }
}