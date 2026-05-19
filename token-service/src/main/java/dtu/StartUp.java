package dtu;

import dtu.application.services.CustomerTokensApplicationServiceFactory;

public class StartUp {
	public static void main(String[] args) throws Exception {
		new StartUp().startUp();
	}

	private void startUp() throws Exception {
		new CustomerTokensApplicationServiceFactory().getService();
	}
}
