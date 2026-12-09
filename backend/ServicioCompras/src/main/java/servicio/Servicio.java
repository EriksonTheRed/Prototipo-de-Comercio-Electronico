package servicio;
import javax.ws.rs.*;
import javax.ws.rs.core.*;
import javax.ws.rs.core.Application;
import java.sql.*;
import javax.sql.DataSource;
import javax.naming.Context;
import javax.naming.InitialContext;
import java.text.SimpleDateFormat;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;

@Path("compras")
public class Servicio extends Application {
  static DataSource pool = null;
  static {
    try {
      String host = System.getenv("MYSQL_HOST");
      String user = System.getenv("MYSQL_USER");
      String password = System.getenv("MYSQL_PASSWORD");
      String dbName = "t92021630081bdgc";
      String url = "jdbc:mysql://" + host + ":3306/" + dbName + "?useSSL=true&requireSSL=true&verifyServerCertificate=false&serverTimezone=UTC";
      com.mysql.cj.jdbc.MysqlDataSource ds = new com.mysql.cj.jdbc.MysqlDataSource();
      ds.setURL(url);
      ds.setUser(user);
      ds.setPassword(password);
      pool = ds;
    } catch(Exception e) { e.printStackTrace(); }
  }
  static ObjectMapper j = new ObjectMapper().setDateFormat(new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS"));

  boolean verifica_acceso(int id_usuario, String token) throws Exception {
    URL url = new URL("http://t92021630081-servicio-usuarios:8080/ServicioUsuarios/usuarios/verifica_acceso?id_usuario=" + id_usuario + "&token=" + token);
    HttpURLConnection conn = (HttpURLConnection)url.openConnection();
    conn.setRequestMethod("GET");
    conn.setRequestProperty("Accept", "application/json");
    if (conn.getResponseCode() != 200) return false;
    BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
    String response = br.readLine();
    br.close();
    return response.contains("\"acceso\":true");
  }

  @POST @Path("alta_articulo") @Consumes(MediaType.APPLICATION_JSON) @Produces(MediaType.APPLICATION_JSON)
  public Response alta(Carrito carrito) throws Exception {
    try {
      if (!verifica_acceso(carrito.id_usuario, carrito.token)) return Response.status(400).entity(j.writeValueAsString(new Respuesta("Acceso denegado"))).build();
      if (carrito.cantidad == null || carrito.cantidad <= 0) throw new Exception("La cantidad debe ser mayor a cero");
      Connection c = pool.getConnection();
      try {
        PreparedStatement s = c.prepareStatement("INSERT INTO stock(id_articulo,cantidad) VALUES (?,?)");
        try {
          s.setInt(1, carrito.id_articulo); s.setInt(2, carrito.cantidad);
          s.executeUpdate();
        } finally { s.close(); }
        c.close();
        return Response.ok(j.writeValueAsString(new Respuesta("OK"))).build();
      } catch (Exception e) { c.close(); throw new Exception(e.getMessage()); }
    } catch (Exception e) { return Response.status(400).entity(j.writeValueAsString(new Respuesta(e.getMessage()))).build(); }
  }

  @PUT @Path("compra_articulo") @Consumes(MediaType.APPLICATION_JSON) @Produces(MediaType.APPLICATION_JSON)
  public Response compra(Carrito carrito) throws Exception {
    try {
      if (!verifica_acceso(carrito.id_usuario, carrito.token)) return Response.status(400).entity(j.writeValueAsString(new Respuesta("Acceso denegado"))).build();
      if (carrito.cantidad == null || carrito.cantidad <= 0) throw new Exception("La cantidad debe ser mayor a cero");
      Connection c = pool.getConnection();
      try {
        PreparedStatement sStock = c.prepareStatement("SELECT cantidad FROM stock WHERE id_articulo=?");
        int cantidad_stock = 0;
        try {
          sStock.setInt(1, carrito.id_articulo);
          ResultSet rs = sStock.executeQuery();
          try { if (rs.next()) cantidad_stock = rs.getInt(1); else throw new Exception("El artÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¾ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â¦ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â­culo no existe"); } finally { rs.close(); }
        } finally { sStock.close(); }
        if (carrito.cantidad > cantidad_stock) return Response.status(400).entity(j.writeValueAsString(new Respuesta("No hay suficientes artÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¾ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â¦ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â­culos en el stock"))).build();
        PreparedStatement sCarrito = c.prepareStatement("SELECT cantidad FROM carrito_compra WHERE id_usuario=? AND id_articulo=?");
        int cantidad_carrito = 0; boolean existe = false;
        try {
          sCarrito.setInt(1, carrito.id_usuario); sCarrito.setInt(2, carrito.id_articulo);
          ResultSet rs = sCarrito.executeQuery();
          try { if (rs.next()) { cantidad_carrito = rs.getInt(1); existe = true; } } finally { rs.close(); }
        } finally { sCarrito.close(); }
        c.setAutoCommit(false);
        try {
          if (!existe) {
            PreparedStatement s1 = c.prepareStatement("INSERT INTO carrito_compra(id_usuario,id_articulo,cantidad) VALUES (?,?,?)");
            try { s1.setInt(1, carrito.id_usuario); s1.setInt(2, carrito.id_articulo); s1.setInt(3, carrito.cantidad); s1.executeUpdate(); } finally { s1.close(); }
          } else {
            PreparedStatement s1 = c.prepareStatement("UPDATE carrito_compra SET cantidad=? WHERE id_usuario=? AND id_articulo=?");
            try { s1.setInt(1, cantidad_carrito + carrito.cantidad); s1.setInt(2, carrito.id_usuario); s1.setInt(3, carrito.id_articulo); s1.executeUpdate(); } finally { s1.close(); }
          }
          PreparedStatement s2 = c.prepareStatement("UPDATE stock SET cantidad=? WHERE id_articulo=?");
          try { s2.setInt(1, cantidad_stock - carrito.cantidad); s2.setInt(2, carrito.id_articulo); s2.executeUpdate(); } finally { s2.close(); }
          c.commit();
        } catch (Exception e) { c.rollback(); throw new Exception(e.getMessage()); }
        finally { c.setAutoCommit(true); c.close(); }
        return Response.ok(j.writeValueAsString(new Respuesta("OK"))).build();
      } catch (Exception e) { c.close(); throw new Exception(e.getMessage()); }
    } catch (Exception e) { return Response.status(400).entity(j.writeValueAsString(new Respuesta(e.getMessage()))).build(); }
  }

  @DELETE @Path("elimina_articulo_carrito_compra") @Produces(MediaType.APPLICATION_JSON)
  public Response elimina_articulo(@QueryParam("id_usuario") int id_usuario, @QueryParam("id_articulo") int id_articulo, @QueryParam("token") String token) throws Exception {
    try {
      if (!verifica_acceso(id_usuario, token)) return Response.status(400).entity(j.writeValueAsString(new Respuesta("Acceso denegado"))).build();
      Connection c = pool.getConnection();
      try {
        PreparedStatement sCarrito = c.prepareStatement("SELECT cantidad FROM carrito_compra WHERE id_usuario=? AND id_articulo=?");
        int cantidad_carrito = 0;
        try {
          sCarrito.setInt(1, id_usuario); sCarrito.setInt(2, id_articulo);
          ResultSet rs = sCarrito.executeQuery();
          try { if (rs.next()) cantidad_carrito = rs.getInt(1); } finally { rs.close(); }
        } finally { sCarrito.close(); }
        PreparedStatement sStock = c.prepareStatement("SELECT cantidad FROM stock WHERE id_articulo=?");
        int cantidad_stock = 0;
        try {
          sStock.setInt(1, id_articulo);
          ResultSet rs = sStock.executeQuery();
          try { if (rs.next()) cantidad_stock = rs.getInt(1); } finally { rs.close(); }
        } finally { sStock.close(); }
        c.setAutoCommit(false);
        try {
          PreparedStatement s1 = c.prepareStatement("UPDATE stock SET cantidad=? WHERE id_articulo=?");
          try { s1.setInt(1, cantidad_stock + cantidad_carrito); s1.setInt(2, id_articulo); s1.executeUpdate(); } finally { s1.close(); }
          PreparedStatement s2 = c.prepareStatement("DELETE FROM carrito_compra WHERE id_usuario=? AND id_articulo=?");
          try { s2.setInt(1, id_usuario); s2.setInt(2, id_articulo); s2.executeUpdate(); } finally { s2.close(); }
          c.commit();
        } catch (Exception e) { c.rollback(); throw new Exception(e.getMessage()); }
        finally { c.setAutoCommit(true); c.close(); }
        return Response.ok(j.writeValueAsString(new Respuesta("OK"))).build();
      } catch (Exception e) { c.close(); throw new Exception(e.getMessage()); }
    } catch (Exception e) { return Response.status(400).entity(j.writeValueAsString(new Respuesta(e.getMessage()))).build(); }
  }

  @DELETE @Path("elimina_carrito_compra") @Produces(MediaType.APPLICATION_JSON)
  public Response elimina_carrito(@QueryParam("id_usuario") int id_usuario, @QueryParam("token") String token) throws Exception {
    try {
      if (!verifica_acceso(id_usuario, token)) return Response.status(400).entity(j.writeValueAsString(new Respuesta("Acceso denegado"))).build();
      Connection c = pool.getConnection();
      try {
        PreparedStatement sCarrito = c.prepareStatement("SELECT id_articulo,cantidad FROM carrito_compra WHERE id_usuario=?");
        ArrayList<int[]> lista = new ArrayList<>();
        try {
          sCarrito.setInt(1, id_usuario);
          ResultSet rs = sCarrito.executeQuery();
          try { while (rs.next()) { int[] par = new int[2]; par[0] = rs.getInt(1); par[1] = rs.getInt(2); lista.add(par); } } finally { rs.close(); }
        } finally { sCarrito.close(); }
        c.setAutoCommit(false);
        try {
          for (int[] par : lista) {
            int id_articulo = par[0]; int cantidad_carrito = par[1];
            PreparedStatement sStock = c.prepareStatement("SELECT cantidad FROM stock WHERE id_articulo=?");
            int cantidad_stock = 0;
            try {
              sStock.setInt(1, id_articulo);
              ResultSet rs = sStock.executeQuery();
              try { if (rs.next()) cantidad_stock = rs.getInt(1); } finally { rs.close(); }
            } finally { sStock.close(); }
            PreparedStatement s1 = c.prepareStatement("UPDATE stock SET cantidad=? WHERE id_articulo=?");
            try { s1.setInt(1, cantidad_stock + cantidad_carrito); s1.setInt(2, id_articulo); s1.executeUpdate(); } finally { s1.close(); }
          }
          PreparedStatement s2 = c.prepareStatement("DELETE FROM carrito_compra WHERE id_usuario=?");
          try { s2.setInt(1, id_usuario); s2.executeUpdate(); } finally { s2.close(); }
          c.commit();
        } catch (Exception e) { c.rollback(); throw new Exception(e.getMessage()); }
        finally { c.setAutoCommit(true); c.close(); }
        return Response.ok(j.writeValueAsString(new Respuesta("OK"))).build();
      } catch (Exception e) { c.close(); throw new Exception(e.getMessage()); }
    } catch (Exception e) { return Response.status(400).entity(j.writeValueAsString(new Respuesta(e.getMessage()))).build(); }
  }

  @GET @Path("consulta_stock") @Produces(MediaType.APPLICATION_JSON)
  public Response consulta_stock(@QueryParam("id_usuario") int id_usuario, @QueryParam("token") String token) throws Exception {
    try {
      if (!verifica_acceso(id_usuario, token)) return Response.status(400).entity(j.writeValueAsString(new Respuesta("Acceso denegado"))).build();
      Connection c = pool.getConnection();
      try {
        PreparedStatement s = c.prepareStatement("SELECT id_articulo, cantidad FROM stock");
        try {
          ResultSet rs = s.executeQuery();
          try {
            ArrayList<Map<String,Object>> lista = new ArrayList<>();
            while (rs.next()) {
              Map<String,Object> m = new HashMap<>();
              m.put("id_articulo", rs.getInt(1));
              m.put("cantidad", rs.getInt(2));
              lista.add(m);
            }
            return Response.ok(j.writeValueAsString(lista)).build();
          } finally { rs.close(); }
        } finally { s.close(); }
      } finally { c.close(); }
    } catch (Exception e) { return Response.status(400).entity(j.writeValueAsString(new Respuesta(e.getMessage()))).build(); }
  }

  @GET @Path("consulta_carrito") @Produces(MediaType.APPLICATION_JSON)
  public Response consulta_carrito(@QueryParam("id_usuario") int id_usuario, @QueryParam("token") String token) throws Exception {
    try {
      if (!verifica_acceso(id_usuario, token)) return Response.status(400).entity(j.writeValueAsString(new Respuesta("Acceso denegado"))).build();
      Connection c = pool.getConnection();
      try {
        PreparedStatement s = c.prepareStatement("SELECT id_articulo, cantidad FROM carrito_compra WHERE id_usuario = ?");
        try {
          s.setInt(1, id_usuario);
          ResultSet rs = s.executeQuery();
          try {
            ArrayList<Map<String, Object>> lista = new ArrayList<>();
            while (rs.next()) {
              int id_articulo = rs.getInt(1);
              int cantidad = rs.getInt(2);
              // Invocar al microservicio de artÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¾Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¾ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬ÃƒÂ¢Ã¢â‚¬Å¾Ã‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â¦ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã¢â‚¬Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡Ãƒâ€šÃ‚Â¬ÃƒÆ’Ã¢â‚¬Â¦Ãƒâ€šÃ‚Â¡ÃƒÆ’Ã†â€™Ãƒâ€ Ã¢â‚¬â„¢ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â‚¬Å¡Ã‚Â¬Ãƒâ€¦Ã‚Â¡ÃƒÆ’Ã†â€™ÃƒÂ¢Ã¢â€šÂ¬Ã…Â¡ÃƒÆ’Ã¢â‚¬Å¡Ãƒâ€šÃ‚Â­culos para obtener los datos
              URL url = new URL("http://t92021630081-servicio-articulos:8080/ServicioArticulos/articulos/consulta_articulos?clave=&id_usuario=" + id_usuario + "&token=" + token);
              HttpURLConnection conn = (HttpURLConnection)url.openConnection();
              conn.setRequestMethod("GET");
              conn.setRequestProperty("Accept", "application/json");
              if (conn.getResponseCode() == 200) {
                BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) response.append(line);
                br.close();
                JsonNode articulos = j.readTree(response.toString());
                for (JsonNode articulo : articulos) {
                  if (articulo.get("id_articulo").asInt() == id_articulo) {
                    Map<String, Object> item = new HashMap<>();
                    item.put("id_articulo", id_articulo);
                    item.put("nombre", articulo.get("nombre").asText());
                    item.put("precio", articulo.get("precio").asDouble());
                    item.put("cantidad", cantidad);
                    if (articulo.has("fotografia") && !articulo.get("fotografia").isNull()) {
                        item.put("fotografia", articulo.get("fotografia"));
                    }
                    lista.add(item);
                    break;
                  }
                }
              }
            }
            return Response.ok(j.writeValueAsString(lista)).build();
          } finally { rs.close(); }
        } finally { s.close(); }
      } finally { c.close(); }
    } catch (Exception e) { return Response.status(400).entity(j.writeValueAsString(new Respuesta(e.getMessage()))).build(); }
  }
}