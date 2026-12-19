package ada.deh.demo.repository;

import ada.deh.demo.model.InboundTransaction;

import java.util.List;

public interface InboundTransactionRepository extends CrudRepository<InboundTransaction, String> {
    List<InboundTransaction> findByItemId(String itemId);
}
