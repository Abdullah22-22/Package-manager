package controllers;

import java.util.List;

public record QueryResult<T>(boolean success, List<T> items, String message) {

    public QueryResult {
        items = List.copyOf(items);
    }
}
