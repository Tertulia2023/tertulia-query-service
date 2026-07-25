\# TERTÚLIA Query Service



Serviço de aplicação responsável por consultas estruturadas sobre o conhecimento mantido pelo TERTÚLIA Kernel.



\## Responsabilidade



O Query Service deverá:



\- receber uma `QueryRequest` estruturada;

\- orquestrar capacidades existentes do TERTÚLIA Kernel;

\- localizar conhecimento relevante;

\- associar evidências e fontes;

\- incorporar avaliação de confiança quando disponível;

\- produzir uma `QueryResponse` rastreável.



Fluxo conceitual:



&#x20;   QueryRequest

&#x20;        ↓

&#x20;   SIT Query Service

&#x20;        ↓

&#x20;   TERTÚLIA Kernel

&#x20;        ↓

&#x20;   QueryResponse



\## Limites



O Query Service não é responsável por:



\- interpretar linguagem natural;

\- implementar Portal, Chat ou aplicativo;

\- modificar a ontologia do Kernel;

\- criar evidências;

\- produzir fatos inexistentes no Kernel;

\- substituir a avaliação epistêmica;

\- definir mecanismos de persistência.



\## Dependência arquitetural



A dependência admitida é:



&#x20;   tertulia-query-service

&#x20;           ↓

&#x20;      tertulia-kernel



O Kernel nunca dependerá do Query Service.



\## Referência



A arquitetura deriva do contrato definido em:



`TERTULIA-EXTERNAL-QUERY-CONTRACT.md`



no repositório `tertulia-kernel`.



\## Roadmap



Implementação correspondente à etapa arquitetural #71 do SIT TERTÚLIA:



\*\*Implement first SIT Query Service.\*\*

