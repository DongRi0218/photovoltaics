package org.example.pvpowersystem2.config;

import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueDeserializer;
import tools.jackson.databind.ValueSerializer;
import tools.jackson.databind.module.SimpleModule;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Jackson 3（Spring Boot 4）日期格式配置：统一 LocalDateTime 序列化/反序列化为 "yyyy-MM-dd HH:mm:ss"。
 *
 * <p>解决请求体里 "2026-12-04 08:00:00" 这种空格分隔的时间无法解析的问题。</p>
 */
@Configuration
public class JacksonConfig {

    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Bean
    public JsonMapperBuilderCustomizer localDateTimeCustomizer() {
        // 注册 LocalDateTime 的序列化与反序列化
        SimpleModule module = new SimpleModule("LocalDateTimeFormatModule");
        module.addSerializer(LocalDateTime.class, new ValueSerializer<LocalDateTime>() {
            @Override
            public void serialize(LocalDateTime value, JsonGenerator gen, SerializationContext ctxt)
                    throws JacksonException {
                gen.writeString(value == null ? null : value.format(DATE_TIME_FORMATTER));
            }
        });
        module.addDeserializer(LocalDateTime.class, new ValueDeserializer<LocalDateTime>() {
            @Override
            public LocalDateTime deserialize(JsonParser p, DeserializationContext ctxt)
                    throws JacksonException {
                String text = p.getText();
                return (text == null || text.isEmpty()) ? null : LocalDateTime.parse(text, DATE_TIME_FORMATTER);
            }
        });
        return builder -> builder.addModule(module);
    }
}
