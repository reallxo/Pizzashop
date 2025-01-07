package kickstart;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kickstart.customer.CustomerManagement;

@Component
public class GlobalInterceptor implements HandlerInterceptor {

    @Autowired
    private CustomerManagement customerManagement;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {

        var currentLocation = customerManagement.getCurrentSession().getLocation();
        if (currentLocation == null) {
            request.setAttribute("currentLocation", "");
        } else {
            request.setAttribute("currentLocation", currentLocation.toString());
        }

        return true;
    }
}