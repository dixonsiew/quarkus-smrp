package org.smrp.controllers.auth;

import java.util.LinkedHashMap;
import java.util.Map;

import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import org.smrp.dtos.LoginDto;
import org.smrp.dtos.RefreshTokenDto;
import org.smrp.services.TokenService;
import org.smrp.services.UserService;

import io.quarkus.security.UnauthorizedException;
import io.smallrye.mutiny.Uni;
import jakarta.validation.Valid;
import jakarta.ws.rs.CookieParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.NewCookie;
import jakarta.ws.rs.core.Response;


@Tag(name = "Auth")
@Path("/o")
public class AuthResource {

    private final TokenService tokenService;
    private final UserService userService;
    
    public AuthResource(TokenService tokenService, UserService userService) {
        this.tokenService = tokenService;
        this.userService = userService;
    }

    @POST
    @Path("/logout")
    public Uni<Response> logout() {
        NewCookie tokenCookie = createCookie("token", "", "/", 0);
        NewCookie refreshTokenCookie = createCookie("refreshToken", "", "/smrp/o/refresh-token", 0);
        return Uni.createFrom().item(Response.ok(Map.of("message", "Logged out successfully"))
            .cookie(tokenCookie, refreshTokenCookie)
            .build());
    }
    
    @POST
    @Path("/token")
    @Produces(MediaType.APPLICATION_JSON)
    public Uni<Response> login(@Valid LoginDto data) {
        UnauthorizedException ex = new UnauthorizedException("Invalid Credentials");
        return userService.findByUsername(data.username())
            .flatMap(user -> {
                if (user == null) {
                    return Uni.createFrom().failure(ex);
                }

                boolean valid = userService.validateCredentials(user, data.password());
                if (!valid) {
                    return Uni.createFrom().failure(ex);
                }

                return userService.updateLastLogin(user.getId())
                    .flatMap(x -> {
                        String token = tokenService.generateAccessToken(user);
                        String refreshToken = tokenService.generateRefreshToken(user);

                        Map<String, String> mx = new LinkedHashMap<>();
                        mx.put("type", "bearer");
                        mx.put("token", token);
                        mx.put("refresh_token", refreshToken);
                        
                        NewCookie cookie = createCookie("token", token, "/", 30 * 24 * 60 * 60);
                        NewCookie refreshCookie = createCookie("refreshToken", refreshToken, "/smrp/o/refresh-token", 3650 * 24 * 60 * 60);
                        return Uni.createFrom().item(Response.ok(mx)
                            .cookie(cookie, refreshCookie)
                            .build());
                    });
            });
    }

    @POST
    @Path("/refresh-token")
    @Produces(MediaType.APPLICATION_JSON)
    public Uni<Response> refresh(@Valid RefreshTokenDto data, @CookieParam("refreshToken") String cookieToken) {
        UnauthorizedException ex = new UnauthorizedException("Invalid Credentials");
        String refreshToken = cookieToken;
        if (cookieToken == null || "".equals(cookieToken)) {
            refreshToken = data.refreshToken();
        }

        if (refreshToken == null || "".equals(refreshToken)) {
            return Uni.createFrom().failure(ex);
        }

        return tokenService.createAccessTokenFromRefreshToken(refreshToken)
            .flatMap(md -> {
                String token = (String) md.get("token");
                String rtoken = (String) md.get("refreshToken");
                
                Map<String, String> mx = new LinkedHashMap<>();
                mx.put("type", "bearer");
                mx.put("token", token);
                mx.put("refresh_token", rtoken);
                
                NewCookie cookie = createCookie("token", token, "/", 30 * 24 * 60 * 60);
                NewCookie refreshCookie = createCookie("refreshToken", rtoken, "/smrp/o/refresh-token", 3650 * 24 * 60 * 60);
                return Uni.createFrom().item(Response.ok(mx)
                    .cookie(cookie, refreshCookie)
                    .build());
            });
    }

    private NewCookie createCookie(String name, String value, String path, int maxAge) {
        return new NewCookie.Builder(name)
            .value(value)
            .httpOnly(true)
            .secure(false)
            .sameSite(NewCookie.SameSite.LAX)
            .path(path)
            .maxAge(maxAge)
            .build();
    }
}
