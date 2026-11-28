# Sistema de Hotel

Sistema de console em Java para gerenciar um hotel: clientes, acomodações (quartos), produtos do frigobar, hospedagens (reservas, check-in e cancelamento), consumos e faturas. Trabalho da disciplina de Programação Orientada a Objetos (UFF).

## Requisitos

- Java 21
- Maven
- Biblioteca `corejava:console:1.0` instalada no repositório Maven local. Ela não está no Maven Central, então é preciso instalá-la antes do primeiro build:

  ```powershell
  mvn install:install-file -Dfile=console.jar -DgroupId=corejava -DartifactId=console -Dversion=1.0 -Dpackaging=jar
  ```

## Como executar

Compile o projeto:

```powershell
mvn compile
```

Depois rode a classe `com.analuizacunha.projeto.Principal` pela IDE ou pelo terminal:

```powershell
mvn exec:java -Dexec.mainClass=com.analuizacunha.projeto.Principal
```

Ao iniciar, o programa lê o arquivo `dados.dat` da pasta onde foi executado. Se o arquivo não existir, ele é criado na saída. Os dados só são gravados quando você escolhe a opção **8. Sair**; fechar o programa de outra forma perde as alterações da sessão.

Para testar rápido, use a opção **7. Carregar dados de exemplo** com o sistema vazio. Ela cadastra 3 clientes, 4 quartos, 4 produtos e 3 hospedagens (uma em andamento, uma reservada para hoje e outra para daqui a 10 dias). As datas são calculadas a partir do dia atual.

## Funcionalidades

| Menu | Operações |
|---|---|
| Clientes | cadastrar, alterar nome ou endereço, remover, listar, buscar por CPF |
| Acomodações | cadastrar, alterar número do quarto ou preço da diária, remover, listar, listar disponíveis num período |
| Produtos | cadastrar, alterar nome ou preço, remover, listar, listar ordenados por nome |
| Hospedagens | fazer reserva, registrar entrada, cancelar reserva, listar, listar hospedagens de um cliente |
| Consumos | registrar, remover, listar, listar consumos de uma hospedagem |
| Faturas | fechar a conta de uma hospedagem, listar, listar faturas de um cliente |

## Regras de negócio

- **Clientes**: o CPF é único. Um cliente com hospedagens não pode ser removido.
- **Acomodações**: o número do quarto é único. Uma acomodação com hospedagens não pode ser removida.
- **Produtos**: um produto com consumos não pode ser removido.
- **Hospedagens**: a saída prevista tem que ser depois da entrada prevista, e o quarto precisa estar livre no período. O preço da diária fica congelado no momento da reserva.
  - A situação é derivada das datas: **Reservada** (sem entrada real), **Em andamento** (com entrada e sem saída) e **Encerrada** (com saída).
  - Só uma hospedagem reservada pode ter a entrada registrada ou ser cancelada.
  - Se o cliente sai antes do previsto, o quarto fica livre a partir da saída real.
- **Consumos**: só podem ser registrados ou removidos em hospedagens em andamento, com quantidade maior que zero. O preço do produto fica congelado no momento do consumo.
- **Faturas**: fechar a conta só é possível em hospedagens em andamento. A saída real é a hora do sistema, e o valor é `diárias previstas × preço da diária + consumos`. Hospedagens de menos de um dia cobram uma diária.

Quando uma regra é violada, o service lança uma exceção específica (pacote `exception`), e o menu mostra a mensagem ao usuário.

## Estrutura do código

```
src/main/java/com/analuizacunha/projeto/
├── Principal.java          menu principal, carga e gravação de dados.dat
├── Principal*.java         submenus de cada entidade
├── model/                  entidades (Cliente, Acomodacao, Produto, Hospedagem, Consumo, Fatura)
├── service/                regras de negócio
├── dao/                    interfaces DAO
│   └── impl/               implementações em memória
├── exception/              exceções de regra de negócio
├── annotation/Id.java      marca o campo de id das entidades
└── util/                   FabricaDeDaos, formatação de datas e moeda, comparadores
```

Como as camadas se ligam:

- **Menus → Services → DAOs.** Os menus só leem a entrada e mostram o resultado; as validações ficam nos services.
- **DAO genérico**: `DaoGenericoImpl<V>` guarda os objetos num `LinkedHashMap` e gera os ids com um contador. Ele encontra o campo anotado com `@Id` por reflexão e chama o `setId` privado.
- **Fábrica de DAOs**: `FabricaDeDaos.getDao(Interface.class)` usa a biblioteca Reflections para achar a única implementação da interface em `dao.impl` e devolve sempre a mesma instância.
- **Persistência**: todos os mapas e contadores são serializados em `dados.dat` com `ObjectOutputStream`. Se as classes mudarem, o arquivo antigo fica incompatível; nesse caso o programa avisa e é preciso apagar `dados.dat`.

## Testes

Os testes ficam em `src/test` e usam JUnit 5 (Jupiter):

```powershell
mvn test
```

Há testes para cada service, para a persistência em arquivo e para os dados de exemplo. `ZeradorDeDaos` limpa os DAOs entre um teste e outro.
