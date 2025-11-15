package com.stayhealthy.monitor.shared.persistence;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public final class InMemoryDocumentStoreClient implements DocumentStoreClient {
    private final Map<String, Map<String, Object>> storage = new HashMap<>();

    @Override
    public void save(String collection, String documentId, Map<String, Object> payload) {
        storage.computeIfAbsent(collection, key -> new HashMap<>())
                .put(documentId, Collections.unmodifiableMap(new HashMap<>(payload)));
    }

    public Map<String, Map<String, Object>> dump() {
        return Collections.unmodifiableMap(storage);
    }
}

