package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import beans.Register;
import beans.Task;
import factory.DBConn;

public class ToDoDAOimpl implements ToDoDAO {

    private Connection con;
    private Statement stmt;
    private PreparedStatement pstmt1, pstmt2, pstmt3, pstmt4, pstmt5;
    private ResultSet rs;

    // Singleton instance
    private static ToDoDAOimpl instance;

    // Private constructor for singleton
    private ToDoDAOimpl() {
        try {
            con = DBConn.getConn();
            stmt = con.createStatement();
            pstmt1 = con.prepareStatement("INSERT INTO register VALUES (?,?,?,?,?,?,?)");
            pstmt2 = con.prepareStatement("INSERT INTO tasks VALUES (?,?,?,?,?)");
            pstmt3 = con.prepareStatement("INSERT INTO taskid_pks VALUES (?,?)");
            pstmt4 = con.prepareStatement("UPDATE taskid_pks SET taskid=? WHERE regid=?");
            pstmt5 = con.prepareStatement("UPDATE tasks SET taskstatus=? WHERE taskid=? AND regid=?");
            // ✅ Fixed parameter order (taskid, regid)
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Singleton getInstance
    public static ToDoDAO getInstance() {
        if (instance == null) {
            instance = new ToDoDAOimpl();
        }
        return instance;
    }

    @Override
    public int register(Register register) {
        int regid = 0;
        try {
            rs = stmt.executeQuery("SELECT MAX(regid) FROM register");
            if (rs.next()) {
                regid = rs.getInt(1);
            }
            regid++;

            pstmt1.setInt(1, regid);
            pstmt1.setString(2, register.getFname());
            pstmt1.setString(3, register.getLname());
            pstmt1.setString(4, register.getEmail());
            pstmt1.setString(5, register.getPass());
            pstmt1.setLong(6, register.getMobile());
            pstmt1.setString(7, register.getAddress());

            int i = pstmt1.executeUpdate();
            if (i == 1) {
                System.out.println("✅ Register successful for ID: " + regid);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return regid;
    }

    @Override
    public int login(String email, String pass) {
        int regid = 0;
        try {
            rs = stmt.executeQuery("SELECT regid FROM register WHERE email='" + email + "' AND pass='" + pass + "'");
            if (rs.next()) {
                regid = rs.getInt(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return regid;
    }

    @Override
    public boolean addTask(Task task, int regid) {
        boolean flag = false;
        boolean isNew = true;
        int i, j = 0;
        int taskid = 0;
        try {
            rs = stmt.executeQuery("SELECT taskid FROM taskid_pks WHERE regid=" + regid);
            if (rs.next()) {
                taskid = rs.getInt(1);
                isNew = false;
            }
            taskid++;
            con.setAutoCommit(false);

            pstmt2.setInt(1, taskid);
            pstmt2.setString(2, task.getTaskName());
            pstmt2.setString(3, task.getTaskDate());
            pstmt2.setInt(4, task.getTaskStatus());
            pstmt2.setInt(5, task.getTaskregid());
            i = pstmt2.executeUpdate();

            if (isNew) {
                pstmt3.setInt(1, regid);
                pstmt3.setInt(2, taskid);
                j = pstmt3.executeUpdate();
            } else {
                pstmt4.setInt(1, taskid);
                pstmt4.setInt(2, regid);
                j = pstmt4.executeUpdate();
            }

            if (i == 1 && j == 1) {
                con.commit();
                flag = true;
                System.out.println("✅ Task added successfully for RegID: " + regid);
            } else {
                con.rollback();
                flag = false;
                System.out.println("❌ Task addition failed");
            }
        } catch (Exception e) {
            try {
                con.rollback();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
        }
        return flag;
    }

    @Override
    public List<Task> findAllTasksByRegId(int regid) {
        List<Task> taskList = new ArrayList<>();
        try {
            rs = stmt.executeQuery("SELECT * FROM tasks WHERE regid=" + regid);
            while (rs.next()) {
                Task task = new Task(
                    rs.getInt(1),    // taskid
                    rs.getString(2), // taskname
                    rs.getString(3), // taskdate
                    rs.getInt(4),    // taskstatus
                    rs.getInt(5)     // regid
                );
                taskList.add(task);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return taskList;
    }

    @Override
    public boolean markTaskCompleted(int taskid, int regid) {
        boolean flag = false;
        PreparedStatement pstmt = null;

        try {
            String sql = "UPDATE tasks SET taskstatus=? WHERE regid=? AND taskid=?";
            pstmt = con.prepareStatement(sql);

            pstmt.setInt(1, 3);      
            pstmt.setInt(2, regid);
            pstmt.setInt(3, taskid);

            int rows = pstmt.executeUpdate();
            System.out.println("Rows updated in DB: " + rows);

            if (rows >= 1) { 
                flag = true;
                System.out.println(taskid + " task marked completed in DB");
            } else {
                System.out.println("No matching task found for taskid=" + taskid + ", regid=" + regid);
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { if (pstmt != null) pstmt.close(); } catch (Exception e) {}
        }

        return flag;
    }
public String getFLNameByRegID(int regId) {
	  String flname = "";
	  try {
	   rs = stmt.executeQuery("select fname, lname from register where regid="+regId+";");
	   if(rs.next()) {
	    String fname = rs.getString(1);
	    String lname = rs.getString(2);
	    flname = fname+" "+lname;
	   }
	  } catch(Exception e) {
	   e.printStackTrace();
	  }
	  return flname;
	 }
}