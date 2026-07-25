# TERTÚLIA Query Service Architecture

**Versão:** 0.1

**Status:** Draft Normativo

**Issue de origem:** #1 — Implement first SIT Query Service

**Referência de roadmap:** SIT TERTÚLIA #71

---

## 1. Missão

O TERTÚLIA Query Service é a camada de aplicação responsável por consultar o conhecimento estruturado pelo TERTÚLIA Kernel.

Sua missão é receber uma consulta estruturada, coordenar capacidades existentes do Kernel e produzir uma resposta estruturada, rastreável e epistemicamente fundamentada.

O Query Service não constitui uma nova camada de conhecimento.

Ele utiliza o conhecimento representado e avaliado pelo Kernel.

---

## 2. Posição arquitetural

A arquitetura deverá preservar a seguinte direção:

    Usuário

       ↓

    Portal / Aplicação / Chat

       ↓

    Interaction Layer

       ↓

    QueryRequest

       ↓

    TERTÚLIA Query Service

       ↓

    TERTÚLIA Kernel

       ↓

    QueryResponse

       ↓

    Interaction Layer

       ↓

    Usuário

O Query Service situa-se entre a camada de interação e o Kernel.

---

## 3. Responsabilidade

Compete ao Query Service:

1. receber uma `QueryRequest` estruturada;

2. validar os elementos mínimos da solicitação;

3. resolver o objeto de conhecimento relacionado à consulta;

4. selecionar capacidades adequadas do Kernel;

5. consultar relações e vizinhanças do KnowledgeGraph;

6. reconstruir processos quando necessário;

7. localizar evidências e fontes relacionadas;

8. incorporar avaliação epistêmica quando disponível;

9. construir rastreabilidade da resposta;

10. produzir uma `QueryResponse` estruturada.

---

## 4. Não constitui responsabilidade

O Query Service não deverá:

- interpretar linguagem natural;

- executar modelos de linguagem;

- implementar Chat;

- implementar Portal;

- definir experiência visual;

- armazenar conhecimento;

- criar fatos;

- criar evidências;

- modificar evidências;

- modificar a ontologia;

- calcular confiança por mecanismo independente;

- substituir o TERTÚLIA Kernel;

- executar processos da realidade;

- produzir conteúdo editorial.

---

## 5. Separação dos componentes TERTÚLIA

As responsabilidades permanecem distintas:

    TERTÚLIA Kernel

    representa, relaciona, reconstrói e qualifica conhecimento

    Execution Engine

    representa acontecimentos da realidade e suas evidências

    Query Service

    consulta e compõe respostas sobre conhecimento existente

    Interaction Layer

    interpreta intenção humana e apresenta respostas

    Product Engine

    organiza produtos, publicações e experiências externas

Nenhum desses componentes deverá absorver responsabilidades pertencentes aos demais.

---

## 6. Dependência com o Kernel

A dependência admitida é:

    tertulia-query-service

            ↓

       tertulia-kernel

A dependência inversa é proibida:

    tertulia-kernel

            X

    tertulia-query-service

O Kernel deverá permanecer compilável, testável e utilizável independentemente do Query Service.

---

## 7. Capacidades do Kernel consumidas

O Query Service poderá orquestrar, entre outras, as seguintes capacidades existentes:

    KnowledgeGraph

    KnowledgeGraphQueryEngine

    KnowledgeGraphPathFinder

    KnowledgeProcessReconstructor

    KnowledgeProcessSnapshot

    KnowledgeEvidence

    KnowledgeSource

    KnowledgeAssertion

    EpistemicSupport

    EpistemicEvaluation

    ConfidenceJudgment

A inclusão de uma capacidade nesta lista não transfere sua responsabilidade para o Query Service.

---

## 8. Contrato externo próprio

O Query Service possuirá contratos próprios de entrada e saída.

A primeira fronteira conceitual será:

    QueryRequest

         ↓

    QueryService

         ↓

    QueryResponse

Os objetos expostos pelo contrato externo não deverão obrigar Portal, Chat ou outros consumidores a conhecer a estrutura interna do Kernel.

Quando necessário, objetos externos serão derivados de objetos do Kernel por mapeamento explícito.

---

## 9. Proteção contra vazamento do Kernel

O Query Service não deverá expor indiscriminadamente objetos internos do Kernel como contrato público.

Exemplo:

    KnowledgeEvidence

           ↓

        mapeamento

           ↓

      AnswerEvidence

Essa separação permite:

- preservar o Kernel;

- evoluir a apresentação externa;

- evitar acoplamento entre interface e ontologia;

- controlar quais informações são publicadas;

- manter rastreabilidade até o objeto original.

O objeto externo não deverá criar conhecimento novo.

Ele representa informação derivada do conhecimento existente.

---

## 10. QueryRequest

`QueryRequest` será a representação estruturada de uma consulta.

Sua definição executável deverá considerar inicialmente:

    subject

    intent

    context

A linguagem natural não pertence a `QueryRequest`.

Exemplo:

    subject = capacitacao-agricultores

    intent  = VERIFY_OCCURRENCE

    context = acao-210v

A transformação de uma pergunta humana nesse contrato será responsabilidade futura da Interaction Layer.

---

## 11. QueryResponse

`QueryResponse` deverá poder representar:

    answer

    evidences

    sources

    confidence

    trace

    limitations

    unresolved contradictions

Nem todos os elementos precisarão estar presentes em toda consulta.

A ausência de evidência ou confiança deverá ser representável sem fabricação de informação.

---

## 12. Rastreabilidade

Toda resposta que declare informação sustentada pelo sistema deverá permitir reconstruir sua origem.

A rastreabilidade poderá utilizar:

    KnowledgeGraphQueryEngine

             ↓

    KnowledgeGraphPathFinder

             ↓

    KnowledgeProcessReconstructor

             ↓

    KnowledgeProcessSnapshot

O Query Service transformará essa estrutura em um `AnswerTrace` apropriado ao contrato externo.

---

## 13. Evidência

Evidências externas deverão ser derivadas de `KnowledgeEvidence`.

O Query Service não poderá criar uma evidência apenas para completar uma resposta.

A identidade e a proveniência da evidência deverão permanecer rastreáveis ao Kernel.

---

## 14. Fonte

Fontes externas deverão ser derivadas de `KnowledgeSource`.

Quando uma evidência estiver associada a uma fonte, essa relação deverá ser preservada na resposta.

O Query Service não poderá atribuir uma fonte que não esteja representada no conhecimento consultado.

---

## 15. Confiança

Quando houver avaliação epistêmica aplicável, o nível de confiança da resposta deverá ser derivado de:

    EpistemicEvaluation

           ↓

    ConfidenceJudgment

O Query Service não poderá criar uma escala paralela de confiança.

Quando não existir avaliação correspondente, a resposta deverá ser capaz de representar confiança não avaliada.

---

## 16. Resposta

O Query Service compõe respostas; ele não inventa conhecimento.

Uma resposta válida deverá distinguir:

1. informação encontrada;

2. informação sustentada por evidência;

3. informação epistemicamente avaliada;

4. informação ausente ou insuficiente.

Não encontrar suporte suficiente também constitui um resultado válido da consulta.

---

## 17. Generalidade

Nenhuma implementação poderá conter regra específica como:

    if acao210v

    if agricultura

    if ACPRM

    if comunidadeUruba

A Ação 210V será o primeiro cenário real de validação, e não um domínio incorporado ao serviço.

O mesmo contrato deverá posteriormente comportar outros processos, inclusive o LIDER Vale do Mamanguape.

---

## 18. Cenário inicial de validação

Pergunta humana futura:

> A capacitação dos agricultores da Ação 210V aconteceu?

Antes de chegar ao Query Service, a Interaction Layer deverá produzir conceitualmente:

    QueryRequest

      subject = capacitacao-agricultores

      intent  = VERIFY_OCCURRENCE

      context = acao-210v

O Query Service deverá então consultar o Kernel e produzir conceitualmente:

    QueryResponse

      answer

        A capacitação possui registro de realização.

      evidence

        Participação dos agricultores.

      source

        Lista de presença / ACPRM.

      confidence

        HIGH.

      trace

        Execução da Ação 210V

        → Capacitação dos agricultores

        → Participação dos agricultores

        → Lista de presença.

Esse resultado deverá ser obtido sem regra específica da Ação 210V.

---

## 19. Tecnologia inicial

A implementação inicial utilizará:

- Java 21;

- Maven;

- JUnit 5.

Essa escolha deverá permitir integração direta com o TERTÚLIA Kernel, atualmente implementado em Java 21 e Maven.

A arquitetura permanece conceitualmente independente dessas tecnologias.

---

## 20. Package base

O package inicial do Query Service será:

    br.org.tertulia.query

Objetos de contrato poderão utilizar:

    br.org.tertulia.query.contract

Serviços de aplicação poderão utilizar:

    br.org.tertulia.query.service

Adaptações ao Kernel poderão utilizar:

    br.org.tertulia.query.kernel

Essa organização poderá evoluir sem alterar os limites arquiteturais definidos neste documento.

---

## 21. Persistência

Persistência não será introduzida na primeira implementação.

O Query Service deverá inicialmente operar sobre capacidades fornecidas pelo Kernel.

Banco de dados, índice de busca ou mecanismo vetorial somente deverão ser considerados quando uma necessidade objetiva de validação justificar sua introdução.

---

## 22. API e transporte

HTTP, REST, GraphQL, mensageria ou qualquer protocolo de transporte estão fora do escopo inicial.

O primeiro objetivo é validar o serviço como capacidade de aplicação.

A exposição por API será uma etapa posterior.

---

## 23. Inteligência artificial

O Query Service não deverá depender de LLM para executar uma consulta estruturada.

Modelos de inteligência artificial poderão futuramente existir na Interaction Layer para:

    linguagem humana

          ↓

    QueryRequest

Esse mecanismo não altera a arquitetura do Query Service.

---

## 24. Invariantes

São invariantes desta arquitetura:

1. Query Service depende do Kernel; Kernel não depende do Query Service.

2. Query Service não interpreta linguagem natural.

3. Query Service não modifica a ontologia.

4. Query Service não cria fatos.

5. Query Service não cria evidências.

6. confiança é derivada da camada epistêmica.

7. rastreabilidade é derivada do conhecimento existente.

8. contratos externos não deverão acoplar consumidores à estrutura interna do Kernel.

9. nenhuma regra específica da Ação 210V poderá integrar o núcleo do serviço.

10. ausência ou insuficiência de conhecimento deverá ser representável.

---

## 25. Primeira implementação

A primeira implementação deverá restringir-se ao mínimo necessário para provar:

    QueryRequest

         ↓

    Query Service

         ↓

    TERTÚLIA Kernel

         ↓

    QueryResponse

com:

    answer

    evidence

    source

    confidence

    trace

utilizando o cenário real da Ação 210V.

---

## 26. Critério arquitetural de conclusão

A fundação arquitetural do Query Service estará validada quando for possível implementar uma consulta estruturada real sem:

- alterar o Kernel;

- alterar a ontologia;

- introduzir linguagem natural;

- introduzir persistência;

- introduzir API;

- introduzir regra específica de domínio;

- duplicar conhecimento.

---

## 27. Próximo contrato

Após a aprovação desta arquitetura deverá ser definido o documento:

`QUERY-SERVICE-CONTRACT.md`

Esse documento especificará os objetos mínimos:

    QueryRequest

    QueryIntent

    QueryContext

    QueryResponse

    AnswerEvidence

    AnswerSource

    AnswerConfidence

    AnswerTrace

Somente depois desses contratos será iniciada a implementação Java.
