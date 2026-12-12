import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

public class CommodityCodeRegistry {
    private Map<String, Double> tariffRates;
    private Map<String, List<String>> requiredPermits;
    private Pattern codePattern = Pattern.compile("^\\d{4}\\d?\\.?\\d{2}\\.?\\d{2}$");

    public CommodityCodeRegistry() {
        tariffRates = new HashMap<String, Double>();
        requiredPermits = new HashMap<String, List<String>>();

        tariffRates.put("0101.21.00", 0.10);
        tariffRates.put("8471.30.00", 0.05);
        requiredPermits.put("0101.21.00", new ArrayList<String>());
        requiredPermits.put("8471.30.00", new ArrayList<String>());
        requiredPermits.get("8471.30.00").add("Відомчий дозвільний документ");
    }

    public double getTariffRate(String code) {
        Double rate = tariffRates.get(code);
        return rate == null ? -1.0 : rate;
    }

    public boolean validateCodeFormat(String code) {
        return code != null && Pattern.matches("\\d{4}\\.\\d{2}\\.\\d{2}", code);
    }

    public List<String> getRequiredPermits(String code) {
        List<String> permits = requiredPermits.get(code);
        return permits == null ? new ArrayList<String>() : new ArrayList<String>(permits);
    }

    public boolean containsCode(String code) {
        return tariffRates.containsKey(code);
    }
}
