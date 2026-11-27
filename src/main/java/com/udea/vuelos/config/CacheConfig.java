package com.udea.vuelos.config;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.udea.vuelos.dto.AerolineaDto;
import com.udea.vuelos.dto.PaginaAerolineas;
import com.udea.vuelos.dto.PaginaVuelos;
import com.udea.vuelos.dto.VueloDto;
import org.springframework.boot.autoconfigure.cache.RedisCacheManagerBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext.SerializationPair;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;

/**
 * Caché en Redis: TTL de 60 s, claves legibles y valores en JSON (con soporte de fechas java.time).
 * Cada caché tiene un serializador tipado, así no hace falta guardar metadatos de clase en el JSON.
 */
@Configuration
public class CacheConfig {

    private static final Duration TTL = Duration.ofSeconds(60);

    private final ObjectMapper mapper = JsonMapper.builder()
            .addModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .build();

    @Bean
    public RedisCacheConfiguration redisCacheConfiguration() {
        return RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(TTL)
                .disableCachingNullValues()
                .prefixCacheNameWith("vuelos-api::")
                .serializeKeysWith(SerializationPair.fromSerializer(new StringRedisSerializer()));
    }

    @Bean
    public RedisCacheManagerBuilderCustomizer cachesTipadas(RedisCacheConfiguration base) {
        return builder -> builder
                .withCacheConfiguration("vuelos", conTipo(base, PaginaVuelos.class))
                .withCacheConfiguration("vuelo", conTipo(base, VueloDto.class))
                .withCacheConfiguration("aerolineas", conTipo(base, PaginaAerolineas.class))
                .withCacheConfiguration("aerolinea", conTipo(base, AerolineaDto.class));
    }

    private <T> RedisCacheConfiguration conTipo(RedisCacheConfiguration base, Class<T> tipo) {
        return base.serializeValuesWith(SerializationPair.fromSerializer(new Jackson2JsonRedisSerializer<>(mapper, tipo)));
    }
}
