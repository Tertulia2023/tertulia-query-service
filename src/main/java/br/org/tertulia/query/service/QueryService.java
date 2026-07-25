package br.org.tertulia.query.service;

import br.org.tertulia.query.contract.QueryRequest;
import br.org.tertulia.query.contract.QueryResponse;

@FunctionalInterface
public interface QueryService {

    QueryResponse execute(QueryRequest request);
}