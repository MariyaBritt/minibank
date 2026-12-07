import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class MiniBank {

    // учебная версия со сбоем D01: в transfer стоит <= вместо <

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
        if (from.getBalance() <= amount) {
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
