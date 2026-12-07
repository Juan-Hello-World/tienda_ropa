.requestMatchers(
        "/api/v1/auth/**",
        "/api/v1/products/**",
        "/api/v1/orders/**",
        "/v3/api-docs/**",
        "/swagger-ui/**"
).permitAll()