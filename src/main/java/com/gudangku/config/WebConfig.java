package com.gudangku.config;

import com.gudangku.converter.StringToKategoriConverter;
import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final StringToKategoriConverter stringToKategoriConverter;

    public WebConfig(StringToKategoriConverter stringToKategoriConverter) {
        this.stringToKategoriConverter = stringToKategoriConverter;
    }

    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addConverter(stringToKategoriConverter);
    }
}