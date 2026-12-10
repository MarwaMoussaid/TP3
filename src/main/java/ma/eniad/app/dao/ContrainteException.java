package ma.eniad.app.dao;
import jakarta.ejb.ApplicationException;
@ApplicationException(rollback = true)
public class ContrainteException extends DonneesException {
    public ContrainteException(String message, Throwable cause) {
        super(message, cause);
    }
}