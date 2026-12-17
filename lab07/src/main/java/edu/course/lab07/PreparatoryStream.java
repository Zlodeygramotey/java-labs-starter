package edu.course.lab07;

import java.util.Comparator;
import java.util.List;

public class PreparatoryStream {

    public List<String> upperNonEmptySorted(List<String> input) {
        return input.stream()
                .filter(s -> !s.isEmpty())
                .map(String::toUpperCase)
                .sorted(Comparator
                        .comparingInt(String::length)
                        .thenComparing(Comparator.naturalOrder()))
                .toList();
    }
}