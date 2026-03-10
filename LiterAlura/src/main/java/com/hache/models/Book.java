package com.hache.models;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.ArrayList;
import java.util.stream.Collectors;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Book {
    @JsonAlias("title")
    private String title;
    @JsonAlias("authors")
    private List<Author> authors = new ArrayList<>();
    @JsonAlias("languages")
    private List<String> languages = new ArrayList<>();
    @JsonAlias("download_count")
    private Integer downloadCount;

    public Book() {
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public List<Author> getAuthors() {
        return authors;
    }

    public void setAuthors(List<Author> authors) {
        this.authors = authors;
    }

    public Integer getDownloadCount() {
        return downloadCount;
    }

    public void setDownloadCount(Integer downloadCount) {
        this.downloadCount = downloadCount;
    }

    public List<String> getLanguages() {
        return languages;
    }

    public void setLanguages(List<String> languages) {
        this.languages = languages;
    }

    public String getSafeTitle() {
        return title == null || title.isBlank() ? "Título no disponible" : title;
    }

    public String getFirstAuthorName() {
        if (authors == null || authors.isEmpty() || authors.get(0) == null) {
            return "Autor no disponible";
        }
        return authors.get(0).getSafeName();
    }

    public String getAuthorsAsText() {
        if (authors == null || authors.isEmpty()) {
            return "Autor no disponible";
        }
        return authors.stream()
                .map(Author::getSafeName)
                .collect(Collectors.joining(", "));
    }

    public String getPrimaryLanguage() {
        if (languages == null || languages.isEmpty()) {
            return "desconocido";
        }
        String language = languages.get(0);
        return language == null || language.isBlank() ? "desconocido" : language;
    }

    @Override
    public String toString() {
        return "Book{" +
                "title='" + getSafeTitle() + '\'' +
                ", authors='" + getAuthorsAsText() + '\'' +
                ", language='" + getPrimaryLanguage() + '\'' +
                ", downloadCount=" + (downloadCount == null ? 0 : downloadCount) +
                '}';
    }
}
