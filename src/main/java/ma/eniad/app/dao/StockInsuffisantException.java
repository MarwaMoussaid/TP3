package ma.eniad.app.dao;
import ma.eniad.app.service.RegleMetierException;
public class StockInsuffisantException extends RegleMetierException {
    public StockInsuffisantException(String message) {
        super(message);
    }
}
