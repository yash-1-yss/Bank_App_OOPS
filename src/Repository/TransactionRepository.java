package Repository;

import domain.Account;
import domain.Transaction;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TransactionRepository {
    private final Map<String, List<Transaction>> txByAccount=new HashMap<>();

    public void add(Transaction transaction) {
        txByAccount.computeIfAbsent(transaction.getAccountNumber(),(k)->new ArrayList<>())
                .add(transaction);

    }

    public List<Transaction> getAll(Account account) {
        return txByAccount.get(account.getAccountNumber());

    }
}
