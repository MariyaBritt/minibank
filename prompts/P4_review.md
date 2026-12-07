# P4 — разбор прогона (шаг D)

Версия промпта: P4 v1. Дата: 06.12.2026. Шаг D карты процесса.
Вход: код из шага C и мои собственные запуски. Запускала сама в терминале,
все 20 сценариев дали ожидаемый вывод, расхождений пока не нашла.

## Цель

Разобрать результаты прогона: проверить, что сценарии действительно покрывают
требования, и найти места, где код может сломаться за пределами сценариев.

## Вход

Код после шага C:

MiniBank.java:

```java
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class MiniBank {

    // сколько слов должно быть в каждой команде
    private static final Map<String, Integer> ARG_COUNT = Map.of(
            "open", 2,
            "deposit", 3,
            "transfer", 4,
            "history", 2);

    private static final Map<String, Account> accounts = new HashMap<>();

    public static void main(String[] args) throws IOException {
        BufferedReader reader = new BufferedReader(
                new InputStreamReader(System.in, StandardCharsets.UTF_8));
        String line;
        while ((line = reader.readLine()) != null) {
            handle(line.trim());
        }
    }

    private static void handle(String line) {
        if (line.isEmpty()) {
            return;
        }
        String[] parts = line.split("\\s+");
        Integer expected = ARG_COUNT.get(parts[0]);
        if (expected == null) {
            System.out.println("ERR CMD");
            return;
        }
        if (parts.length != expected) {
            System.out.println("ERR ARGS");
            return;
        }
        switch (parts[0]) {
            case "open":
                open(parts[1]);
                break;
            case "deposit":
                deposit(parts[1], parts[2]);
                break;
            case "transfer":
                transfer(parts[1], parts[2], parts[3]);
                break;
            case "history":
                history(parts[1]);
                break;
        }
    }

    private static void open(String id) {
        if (!id.matches("[A-Za-z0-9]{1,8}")) {
            System.out.println("ERR ID");
            return;
        }
        if (accounts.containsKey(id)) {
            System.out.println("ERR EXISTS");
            return;
        }
        accounts.put(id, new Account());
        System.out.println("OK");
    }

    private static void deposit(String id, String text) {
        Account account = accounts.get(id);
        if (account == null) {
            System.out.println("ERR NOACC");
            return;
        }
        long amount = readAmount(text);
        if (amount == 0) {
            System.out.println("ERR AMOUNT");
            return;
        }
        account.deposit(amount);
        System.out.println("OK " + account.getBalance());
    }

    private static void transfer(String fromId, String toId, String text) {
        Account from = accounts.get(fromId);
        Account to = accounts.get(toId);
        if (from == null || to == null) {
            System.out.println("ERR NOACC");
            return;
        }
        if (from == to) {
            System.out.println("ERR SAME");
            return;
        }
        long amount = readAmount(text);
        if (amount == 0) {
            System.out.println("ERR AMOUNT");
            return;
        }
        if (from.getBalance() < amount) {
            System.out.println("ERR FUNDS");
            return;
        }
        from.transferOut(amount);
        to.transferIn(amount);
        System.out.println("OK " + from.getBalance());
    }

    private static void history(String id) {
        Account account = accounts.get(id);
        if (account == null) {
            System.out.println("ERR NOACC");
            return;
        }
        if (account.getHistory().isEmpty()) {
            System.out.println("EMPTY");
            return;
        }
        for (String record : account.getHistory()) {
            System.out.println(record);
        }
    }

    // 1..999999, без знака, точки и ведущих нулей; 0 значит "ошибка"
    private static long readAmount(String text) {
        if (!text.matches("[1-9][0-9]{0,5}")) {
            return 0;
        }
        return Long.parseLong(text);
    }
}
```

Account.java:

```java
import java.util.ArrayList;
import java.util.List;

public class Account {

    private long balance;
    private final List<String> history = new ArrayList<>();

    public long getBalance() {
        return balance;
    }

    public List<String> getHistory() {
        return history;
    }

    // суммы везде в копейках, поэтому long, а не double
    public void deposit(long amount) {
        balance = balance + amount;
        history.add("DEPOSIT " + amount);
    }

    public void transferOut(long amount) {
        balance = balance - amount;
        history.add("TRANSFER_OUT " + amount);
    }

    public void transferIn(long amount) {
        balance = balance + amount;
        history.add("TRANSFER_IN " + amount);
    }
}
```

Результаты прогона: сценарии T01–T20 из `docs/scenarios.md` запущены командой
`java -cp out MiniBank < tests/input/Txx_input.txt`, вывод совпал с ожидаемым во
всех двадцати случаях, код возврата 0, в stderr пусто. Файлы вывода лежат в
`evidence/`.

## Действие

1. Сверь код с требованиями R01–R10 и скажи, какое требование каким местом кода
   выполняется.
2. Перечисли, что сценариями T01–T20 не проверяется вообще.
3. Назови два-три самых рискованных места, где при другом вводе поведение может
   разойтись с требованиями, и объясни почему.

## Ограничения

- Код не переписывай и не присылай исправленную версию.
- Новые сценарии не придумывай, только назови, чего не хватает.
- Требования не меняй, новых команд не предлагай.
- Не утверждай, что программа работает: запусков ты не делал, вывод дала я.

## Выход

Таблица: `ID требования | где выполняется в коде | проверено сценарием или нет |
риск`. После таблицы — список непроверенного и два-три предложения о том, где
код может сломаться за пределами сценариев.

## Критерий успешности

Все R01–R10 упомянуты; для каждого сказано, проверен он сценарием или нет;
риски привязаны к конкретным строкам или методам, а не описаны общими словами.

## Действия при неопределённости

Если по коду нельзя понять, выполняется ли требование, так и напиши и назови,
какой сценарий это бы закрыл. Ничего не додумывай за меня.
