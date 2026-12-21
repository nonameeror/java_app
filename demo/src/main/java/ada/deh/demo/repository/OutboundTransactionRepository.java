package ada.deh.demo.repository;

import ada.deh.demo.model.OutboundTransaction;

import java.util.List;

public interface OutboundTransactionRepository extends CrudRepository<OutboundTransaction, String> {
    List<OutboundTransaction> findByItemId(String itemId);
}
