package edu.course.lab07;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PreparatoryStreamTest {

    private final PreparatoryStream prep = new PreparatoryStream();

    @Test
    void upperNonEmptySorted_expectedOrder() {
        List<String> input = new ArrayList<>(
                List.of("java", "", "git", "maven", "api"));
        List<String> copy = new ArrayList<>(input);

        List<String> result = prep.upperNonEmptySorted(input);

        assertEquals(List.of("API", "GIT", "JAVA", "MAVEN"), result);
        assertEquals(copy, input);
    }
}