package br.org.tertulia.query.service;

import br.org.tertulia.query.contract.QueryIntent;
import br.org.tertulia.query.contract.QueryRequest;
import br.org.tertulia.query.contract.QueryResponse;

import java.util.Map;
import java.util.Objects;

public final class DefaultQueryService
        implements QueryService {

    private final Map<QueryIntent, QueryService> handlers;

    public DefaultQueryService(
            Map<QueryIntent, QueryService> handlers
    ) {
        Objects.requireNonNull(
                handlers,
                "handlers must not be null"
        );

        for (Map.Entry<QueryIntent, QueryService> entry
                : handlers.entrySet()) {

            Objects.requireNonNull(
                    entry.getKey(),
                    "handler intent must not be null"
            );

            Objects.requireNonNull(
                    entry.getValue(),
                    "handler must not be null"
            );
        }

        this.handlers = Map.copyOf(handlers);
    }

    @Override
    public QueryResponse execute(
            QueryRequest request
    ) {
        Objects.requireNonNull(
                request,
                "request must not be null"
        );

        QueryService handler =
                handlers.get(request.getIntent());

        if (handler == null) {
            throw new IllegalArgumentException(
                    "unsupported query intent: "
                            + request.getIntent()
            );
        }

        return handler.execute(request);
    }
}