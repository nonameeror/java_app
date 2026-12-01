package ada.deh.demo.repository;

import ada.deh.demo.model.Rack;
import ada.deh.demo.repository.json.GenericJsonRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

@Repository
public class JsonRackRepository extends GenericJsonRepository<Rack> {

    @Autowired
    public JsonRackRepository(ObjectMapper objectMapper) {
        super(objectMapper, Rack.class, "data/racks.json");
    }
}