package us.bringardner.parley.sql.config;

import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.SwingUtilities;
import javax.swing.event.AncestorEvent;
import javax.swing.event.AncestorListener;

import us.bringardner.parley.files.credentials.CredentialException;
import us.bringardner.parley.files.credentials.CredentialRef;
import us.bringardner.parley.files.credentials.CredentialRequest;
import us.bringardner.parley.files.credentials.Credentials;

/**
 * Saved profile passwords, kept in Parley's encrypted keystore (~/.parley/credentials.p12).
 * The configuration file holds only a reference to each one.
 */
public final class PasswordStore {

	private static final System.Logger LOG = System.getLogger(PasswordStore.class.getName());

	private static final CredentialRequest REQUEST = CredentialRequest.forProperty("Parley SQL profile password");

	/** References the configuration has used, so ones it drops can be removed from the keystore. */
	private static final Set<String> known = new HashSet<>();

	static {
		Credentials.setPrompter(new Credentials.Prompter() {
			@Override
			public char[] ask(String label, CredentialRequest request) {
				return prompt(label);
			}
			@Override
			public boolean canAsk(CredentialRequest request) {
				return !GraphicsEnvironment.isHeadless();
			}
		});
	}

	private PasswordStore() {
	}

	static synchronized void remember(String ref) {
		if( ref != null ) {
			known.add(ref);
		}
	}

	/** The password a reference stands for.  Asks for the master password the first time. */
	static String read(String ref) throws CredentialException {
		char[] secret = Credentials.secret(ref, REQUEST);
		try {
			return new String(secret);
		} finally {
			Arrays.fill(secret, '\0');
		}
	}

	private static String add(String password) throws CredentialException {
		CredentialRef ref = new CredentialRef("keystore", "parley-sql-"+UUID.randomUUID());
		char[] secret = password.toCharArray();
		try {
			Credentials.store(ref, secret);
		} finally {
			Arrays.fill(secret, '\0');
		}
		remember(ref.toString());
		return ref.toString();
	}

	/**
	 * Moves every password that an older version saved in the configuration file into the keystore.
	 * All or nothing: if anything fails or is cancelled, the file is left as it was.
	 */
	public static synchronized void migrate(Configuration config) {
		List<JarFileProfile> old = new ArrayList<>();
		for (JarFileProfile p : config.getProfiles()) {
			if( p.hasOldStylePassword()) {
				old.add(p);
			}
		}
		if( old.isEmpty()) {
			return;
		}
		List<String> refs = new ArrayList<>();
		try {
			for (JarFileProfile p : old) {
				refs.add(add(p.getPassword()));
			}
			for (int i = 0; i < old.size(); i++) {
				old.get(i).setPasswordRef(refs.get(i));
			}
			config.save();
		} catch (IOException e) {
			for (JarFileProfile p : old) {
				p.setPasswordRef(null);
			}
			warn("Your saved passwords were not moved, and the configuration file is unchanged.\n"
					+"Parley SQL will try again the next time it starts.\n\n"+e.getMessage());
		}
	}

	/** Before the configuration is written: put new passwords in the keystore. */
	static synchronized void secure(List<JarFileProfile> profiles) {
		String failed = null;
		for (JarFileProfile p : profiles) {
			if( p.isSavePassword() && p.needsStoring()) {
				try {
					p.setPasswordRef(add(p.getPassword()));
				} catch (CredentialException e) {
					failed = e.getMessage();
					// don't ask again for each remaining profile
					break;
				}
			} else if( !p.isSavePassword()) {
				try {
					p.forgetPasswordRef();
				} catch (CredentialException e) {
					// keep the reference, so the password still works until Parley SQL exits
				}
			}
		}
		if( failed != null ) {
			warn("A new password was not saved. The rest of the configuration was.\n\n"+failed);
		}
	}

	/** After the configuration is written: drop passwords it no longer refers to. */
	static synchronized void removeUnused(List<JarFileProfile> profiles) {
		Set<String> used = new HashSet<>();
		for (JarFileProfile p : profiles) {
			used.add(p.getPasswordRef());
		}
		for (String ref : new ArrayList<>(known)) {
			if( !used.contains(ref)) {
				try {
					Credentials.remove(CredentialRef.parse(ref).orElseThrow(IllegalStateException::new));
					known.remove(ref);
				} catch (CredentialException e) {
					// an unused entry stays in the encrypted keystore
				}
			}
		}
	}

	private static void warn(String message) {
		if( GraphicsEnvironment.isHeadless()) {
			LOG.log(System.Logger.Level.WARNING, String.valueOf(message));
		} else {
			JOptionPane.showMessageDialog(null, message, "Saved passwords", JOptionPane.WARNING_MESSAGE);
		}
	}

	private static char[] prompt(String label) {
		char[][] answer = new char[1][];
		Runnable ask = () -> {
			JPasswordField field = new JPasswordField(30);
			// put the cursor in the field when the dialog opens
			field.addAncestorListener(new AncestorListener() {
				public void ancestorAdded(AncestorEvent event) {
					SwingUtilities.invokeLater(field::requestFocusInWindow);
				}
				public void ancestorRemoved(AncestorEvent event) {
				}
				public void ancestorMoved(AncestorEvent event) {
				}
			});
			JPanel panel = new JPanel(new java.awt.GridLayout(0, 1));
			panel.add(new JLabel("Parley SQL keeps saved passwords encrypted."));
			panel.add(new JLabel(label));
			panel.add(field);
			if( JOptionPane.showConfirmDialog(null, panel, "Master password",
					JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION ) {
				answer[0] = field.getPassword();
			}
		};
		if( SwingUtilities.isEventDispatchThread()) {
			ask.run();
		} else {
			try {
				SwingUtilities.invokeAndWait(ask);
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
			} catch (InvocationTargetException e) {
				throw new IllegalStateException(e.getCause());
			}
		}
		return answer[0];
	}
}
