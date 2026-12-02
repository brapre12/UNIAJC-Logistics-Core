package com.uniajc.logistics.repository;
import com.uniajc.logistics.dominio.Pedido;
import java.sql.*; import java.nio.file.*; import java.util.*;
public class SQLitePedidoRepository implements PedidoRepository {
    private final String url;
    public SQLitePedidoRepository(String archivo) {
        try { Path p=Path.of(archivo); if(p.getParent()!=null) Files.createDirectories(p.getParent()); }
        catch(Exception e){throw new IllegalStateException("No se pudo crear la carpeta de base de datos",e);}
        url="jdbc:sqlite:"+archivo; inicializar();
    }
    private Connection conectar() throws SQLException { return DriverManager.getConnection(url); }
    private void inicializar() {
        try(Connection c=conectar(); Statement s=c.createStatement()) {
            s.executeUpdate("CREATE TABLE IF NOT EXISTS pedidos (id INTEGER PRIMARY KEY, cliente TEXT, correo TEXT, direccion TEXT, zona TEXT, estado TEXT, envio TEXT, subtotal REAL, costo_envio REAL, descuento REAL, total REAL, creado TEXT DEFAULT CURRENT_TIMESTAMP)");
        } catch(SQLException e){throw new IllegalStateException("Error inicializando SQLite",e);}
    }
    public void guardar(Pedido p) {
        String sql="INSERT OR REPLACE INTO pedidos(id,cliente,correo,direccion,zona,estado,envio,subtotal,costo_envio,descuento,total) VALUES(?,?,?,?,?,?,?,?,?,?,?)";
        try(Connection c=conectar(); PreparedStatement ps=c.prepareStatement(sql)) {
            ps.setLong(1,p.id()); ps.setString(2,p.cliente().nombre()); ps.setString(3,p.cliente().correo());
            ps.setString(4,p.direccion()); ps.setString(5,p.zonaDestino()); ps.setString(6,p.estado());
            ps.setString(7,p.estrategia().nombre()); ps.setDouble(8,p.subtotal()); ps.setDouble(9,p.costoEnvio());
            ps.setDouble(10,p.descuentoPorcentaje()); ps.setDouble(11,p.total()); ps.executeUpdate();
        } catch(SQLException e){throw new IllegalStateException("No se pudo guardar el pedido",e);}
    }
    public List<String> listarResumenes() {
        List<String> r=new ArrayList<>();
        try(Connection c=conectar(); Statement s=c.createStatement(); ResultSet rs=s.executeQuery("SELECT id,cliente,estado,envio,total FROM pedidos ORDER BY id DESC")) {
            while(rs.next()) r.add("#"+rs.getLong("id")+" | "+rs.getString("cliente")+" | "+rs.getString("estado")+" | "+rs.getString("envio")+" | $"+String.format(Locale.US,"%.2f",rs.getDouble("total")));
        } catch(SQLException e){throw new IllegalStateException("No se pudieron consultar pedidos",e);}
        return r;
    }
}
