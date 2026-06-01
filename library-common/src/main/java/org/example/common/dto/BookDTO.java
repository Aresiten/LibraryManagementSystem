package org.example.common.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * Data Transfer Object for Book entity
 * Used for inter-service communication via REST APIs
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Book Data Transfer Object")
public class BookDTO {

    @JsonProperty("id")
    @Schema(example = "1")
    private Integer id;

    @JsonProperty("title")
    @Schema(example = "The Hobbit")
    @NotBlank(message = "Title is required")
    private String title;

    @JsonProperty("author")
    @Schema(example = "J.R.R. Tolkien")
    @NotBlank(message = "Author is required")
    private String author;

    @JsonProperty("isbn")
    @Schema(example = "9780261102217")
    @NotBlank(message = "ISBN is required")
    private String isbn;

    @JsonProperty("genre")
    @Schema(example = "Fantasy")
    @NotBlank(message = "Genre is required")
    private String genre;

    @JsonProperty("publishedDate")
    @Schema(example = "1937-09-21")
    private LocalDate publishedDate;

    @JsonProperty("availableCopies")
    @Schema(example = "3")
    @Min(value = 0, message = "Available copies cannot be negative")
    private Integer availableCopies;

    @JsonProperty("totalCopies")
    @Schema(example = "5")
    @NotNull(message = "Total copies is required")
    @Min(value = 0, message = "Total copies cannot be negative")
    private Integer totalCopies;
}
