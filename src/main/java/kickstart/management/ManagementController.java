package kickstart.management;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import kickstart.customer.CustomerManagement;
import org.springframework.ui.Model;
import kickstart.ovens.OvenManager;
@Controller
public class ManagementController {
	private CustomerManagement customerManagement;
	private OvenManager ovenManager;

	@Autowired
	public ManagementController(CustomerManagement customerManagement, OvenManager ovenManager) {
		this.customerManagement = customerManagement;
		this.ovenManager = ovenManager;
	}

	@PreAuthorize("hasRole('BOSS')")
	@GetMapping("/management")
	public String management(Model model) {
		model.addAttribute("customers", customerManagement.findAll());
		model.addAttribute("ovens", ovenManager.getOvens().values());
		return "management";
	}

}
