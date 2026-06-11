package com.cars.car_service_booking_system.keycloak;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.convert.converter.Converter;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimNames;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import static java.util.stream.Collectors.toSet;

@Slf4j
@Component
public class KeycloakJwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    @Value("${jwt.auth.converter.principle-attribute}")
    private String principleAttribute;
    @Value("${jwt.auth.converter.resource-id}")
    private String resourceId;

    @Override
    public AbstractAuthenticationToken convert(@NonNull Jwt source) {
        log.info("inside the jwt converter...");
        return new JwtAuthenticationToken(
                source,
                Stream.concat(
                        Stream.concat(
                                new JwtGrantedAuthoritiesConverter().convert(source).stream(),
                                extractAccountRoles(source).stream()
                        ),
                        extractClientRoles(source).stream()
                ).collect(toSet()),
                getPrincipleClaimName(source)
        );
    }

    private String getPrincipleClaimName(Jwt jwt) {
        return jwt.getClaim(
                principleAttribute != null ? principleAttribute : JwtClaimNames.SUB
        );
    }


    private Collection<? extends GrantedAuthority> extractAccountRoles(Jwt jwt) {

        Map<String, Object> resourceAccess = jwt.getClaim("resource_access");

        if (resourceAccess == null || resourceAccess.get("account") == null) {
            return Set.of();
        }

        Map<String, Object> account = (Map<String, Object>) resourceAccess.get("account");

        Collection<String> roles = (Collection<String>) account.get("roles");

        return roles.stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.replace("-", "_")))
                .collect(toSet());
    }


    private Collection<? extends GrantedAuthority> extractClientRoles(Jwt jwt) {

        Map<String, Object> resourceAccess = jwt.getClaim("resource_access");

        if (resourceAccess == null || resourceAccess.get(resourceId) == null) {
            return Set.of();
        }

        Map<String, Object> client = (Map<String, Object>) resourceAccess.get(resourceId);

        Collection<String> roles = (Collection<String>) client.get("roles");

        return roles.stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                .collect(toSet());
    }
}