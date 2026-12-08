# Sistema de Pedidos

Integrantes: Hugo Gabriel (completar nome e demais integrantes).

Sistema simples de cadastro de pedidos de um bar. Usa JDBC para cadastrar, listar, editar e excluir pedidos. Uma thread por pedido simula o preparo em cinco segundos, sem travar o menu.

## Como executar

1. Instale Java JDK 17 e Maven.
2. Abra a pasta que contém o pom.xml no terminal do VS Code.
3. Execute `mvn compile exec:java` (internet necessária na primeira execução para baixar dependências).

O SQLite cria o arquivo pedidos.db automaticamente. A classe Conexao executa o script database/schema.sql na inicialização. Não é necessário instalar servidor, usuário ou senha. A URL do banco fica em Conexao.java.

## Teste

Cadastre três pedidos, liste, edite um e exclua outro. Escolha a opção 5 para processar os dois restantes simultaneamente. Liste novamente após cinco segundos para verificar o status CONCLUIDO. A opção 0 aguarda as threads antes de sair.

Cada operação usa sua própria conexão. O UPDATE condicional impede que duas threads assumam o mesmo pedido. O tempo de espera do SQLite ajuda a lidar com escritas simultâneas. Pedidos em preparo não podem ser excluídos e apenas pendentes podem ser editados. Se houver falha durante o preparo, um pedido pode permanecer em EM PREPARO.
