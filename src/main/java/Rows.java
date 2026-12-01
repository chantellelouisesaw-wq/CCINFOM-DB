import java.sql.*;
import java.util.*;

//this is just a helper
public class Rows {
    public static List<Map<String, Object>> of(ResultSet rs) throws SQLException {
        List<Map<String, Object>> list = new ArrayList<>();
        try (rs) {
            ResultSetMetaData meta = rs.getMetaData();
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                for (int i = 1; i <= meta.getColumnCount(); i++) {
                    Object v = rs.getObject(i);
                    if (v instanceof java.sql.Date || v instanceof java.time.LocalDate
                            || v instanceof java.sql.Timestamp) v = v.toString();
                    row.put(meta.getColumnLabel(i), v);
                }
                list.add(row);
            }
        }
        return list;
    }
}
