package servlets;

import java.io.IOException;
import java.io.PrintWriter;

import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import beans.Task;
import dao.ToDoDAO;
import dao.ToDoDAOimpl;

@WebServlet("/AddTaskServlet")
public class AddTaskServlet extends HttpServlet {
  public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
    response.setContentType("text/html");
    PrintWriter out = response.getWriter();
    ServletContext context = getServletContext();
    
    // ✅ Get existing session, don't create a new one
    HttpSession session = request.getSession(false);
    
    // ✅ Check if session or regId is missing (user not logged in)
    if (session == null || session.getAttribute("regId") == null) {
      response.sendRedirect("login.jsp");
      return;
    }
    
    // ✅ Retrieve regId safely
    int regId = (Integer) session.getAttribute("regId");
    
    // ✅ Get form data
    String taskName = request.getParameter("taskName").trim();
    String taskDate = request.getParameter("taskDate").trim();    
    int taskStatus = Integer.parseInt(request.getParameter("taskStatus").trim());
    
    // ✅ Create Task object
    Task task = new Task(0, taskName, taskDate, taskStatus, regId);
    
    // ✅ Insert into DB
    ToDoDAO dao = ToDoDAOimpl.getInstance();
    boolean flag = dao.addTask(task, regId);
    
    // ✅ Redirect based on result
    if (flag) {
      context.getRequestDispatcher("/ViewTasks.jsp").forward(request, response);
    } else {
      out.println("Task Failed, Task not added");
    }    
  }
}
