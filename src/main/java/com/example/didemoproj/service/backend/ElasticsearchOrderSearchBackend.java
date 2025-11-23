package com.example.didemoproj.service.backend;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import com.example.didemoproj.domain.Order;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name = "search.backend", havingValue = "elastic")
public class ElasticsearchOrderSearchBackend implements OrderSearchPort {

    private final ElasticsearchClient elasticsearchClient;

    public ElasticsearchOrderSearchBackend(ElasticsearchClient elasticsearchClient) {
        this.elasticsearchClient = elasticsearchClient;
    }

    @Override
    public List<Order> searchOrders(String keyword) {
        try {
            SearchResponse<Order> response = elasticsearchClient.search(s -> s
                    .index("orders")
                    .query(q -> q.multiMatch(m -> m.fields("code", "customerName").query(keyword))), Order.class);
            List<Order> result = new ArrayList<>();
            for (Hit<Order> hit : response.hits().hits()) {
                Order src = hit.source();
                if (src != null) {
                    result.add(src);
                }
            }
            return result;
        } catch (IOException e) {
            throw new RuntimeException("Failed to search Elasticsearch", e);
        }
    }
}
