package org.example.model.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Represents a book in the library catalog")
public class Book {

    @Schema(description = "Unique identifier", example = "1")
    private int id;

    @Schema(description = "Title of the book", example = "The Hobbit")
    private String title;

    @Schema(description = "Author of the book", example = "J. R. R. Tolkien")
    private String author;

    @Schema(description = "ISBN number", example = "9780261102217")
    private String isbn;

    @Schema(description = "Genre of the book", example = "Fantasy")
    private String genre;

    @Schema(description = "Publication date", example = "1937-09-21")
    private LocalDate publishedDate;

    @Schema(description = "Number of copies currently available for loan", example = "3")
    private int availableCopies;

    @Schema(description = "Total number of copies owned by the library", example = "5")
    private int totalCopies;
}
