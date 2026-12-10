/*
 * Copied into Henshin from org.eclipse.papyrus.infra.gmfdiag.tooling.runtime 3.1.0
 * (https://gitlab.eclipse.org/eclipse/papyrus/org.eclipse.papyrus-classic, commit 15340f43),
 * which continues the runtime of GMF Tooling, and reduced to the parts Henshin uses.
 * This file is made available under the terms of the Eclipse Public License 2.0
 * (https://www.eclipse.org/legal/epl-2.0/).
 *
 * SPDX-License-Identifier: EPL-2.0
 */
package org.eclipse.emf.henshin.diagram.runtime;

import org.eclipse.core.runtime.ILog;
import org.eclipse.core.runtime.IStatus;
import org.eclipse.core.runtime.Plugin;
import org.eclipse.core.runtime.Status;

public class LogHelper {

	private final Plugin myPlugin;

	private final String myId;

	private final ILog myLog;

	public LogHelper(Plugin plugin) {
		myPlugin = plugin;
		myId = plugin.getBundle().getSymbolicName();
		myLog = myPlugin.getLog();
	}

	public void logError(String error, Throwable throwable) {
		if (error == null && throwable != null) {
			error = throwable.getMessage();
		}
		myLog.log(new Status(IStatus.ERROR, myId, notNull(error), throwable));
		debug(error, throwable);
	}

	public void logInfo(String message, Throwable throwable) {
		if (message == null && throwable != null) {
			message = throwable.getMessage();
		}
		myLog.log(new Status(IStatus.INFO, myId, notNull(message), throwable));
		debug(message, throwable);
	}

	private static String notNull(String text) {
		return text == null ? "" : text;
	}

	private void debug(String message, Throwable throwable) {
		if (!myPlugin.isDebugging()) {
			return;
		}
		if (message != null) {
			System.err.println(message);
		}
		if (throwable != null) {
			throwable.printStackTrace();
		}
	}
}
