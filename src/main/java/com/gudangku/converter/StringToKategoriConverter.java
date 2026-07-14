package com.gudangku.converter;

import com.gudangku.model.Kategori;
import com.gudangku.repository.KategoriRepository;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class StringToKategoriConverter implements Converter<String, Kategori> {

    private final KategoriRepository kategoriRepository;

    public StringToKategoriConverter(KategoriRepository kategoriRepository) {
        this.kategoriRepository = kategoriRepository;
    }

    @Override
    public Kategori convert(String id) {
        if (id == null || id.isEmpty()) return null;
        return kategoriRepository.findById(Long.valueOf(id)).orElse(null);
    }
}