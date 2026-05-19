package dtu;

import dtu.application.services.ReportApplicationServiceFactory;

public class StartUp {
	public static void main(String[] args) throws Exception {
		new StartUp().startUp();
	}

	private void startUp() throws Exception {
		new ReportApplicationServiceFactory().getService();
	}
}
