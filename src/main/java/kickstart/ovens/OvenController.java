package kickstart.ovens;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;


//To-Do: nur Mitarbeiter / BOSS darf die seite sehen


@Controller
public class OvenController {
	private final OvenManager ovenManager;

	@Autowired
	public OvenController(OvenManager ovenManager) {
		this.ovenManager = ovenManager;
	}

	@GetMapping("/ovens")
	public String ovens(Model model) {
		model.addAttribute("ovens", ovenManager.getOvens().values());
		return "ovens";
	}

	@PostMapping("/ovens/occupy")
	public String occupyOven(@RequestParam("id") int id) {
		ovenManager.occupyOven(id);
		return "redirect:/ovens";
	}

	@PostMapping("/ovens/free")
	public String freeOven(@RequestParam("id") int id) {
		ovenManager.occupyOven(id);
		return "redirect:/ovens";
	}

	// auto update timers
	@Scheduled(fixedRate = 1000)
	public void updateOvensTime() {
		ovenManager.updateOvenTimers();
	}
}
