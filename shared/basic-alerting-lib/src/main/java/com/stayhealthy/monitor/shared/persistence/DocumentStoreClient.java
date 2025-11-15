package com.stayhealthy.monitor.shared.persistence;

import java.util.Map;

public interface DocumentStoreClient {
    void save(String collection, String documentId, Map<String, Object> payload);
}

