package dtu;

import dtu.application.services.PaymentApplicationServiceFactory;

public class StartUp {
	public static void main(String[] args) throws Exception {
		new StartUp().startUp();
	}

	private void startUp() throws Exception {
		new PaymentApplicationServiceFactory().getService();
	}
}
