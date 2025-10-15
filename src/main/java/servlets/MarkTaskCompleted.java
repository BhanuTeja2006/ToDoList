package servlets;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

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


@WebServlet("/MarkTaskCompletedServlet")
public class MarkTaskCompleted extends HttpServlet {
  public void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
    response.setContentType("text/html");
    PrintWriter out=response.getWriter();
    HttpSession session=request.getSession();
    ServletContext context=getServletContext();
    
    int regId=Integer.parseInt(request.getParameter("regId"));
    int taskId=Integer.parseInt(request.getParameter("taskId"));
    
    ToDoDAO dao=ToDoDAOimpl.getInstance();
    boolean flag=dao.markTaskCompleted(taskId, regId);
    if (flag) {
        List<Task> updatedTasks = dao.findAllTasksByRegId(regId);
        request.setAttribute("taskList", updatedTasks);
        request.getRequestDispatcher("ViewTasks.jsp").forward(request, response);
    } else {
        out.println("<h3 style='color:red;'>TX Failed: Task not marked as completed.</h3>");
    }
  }
}