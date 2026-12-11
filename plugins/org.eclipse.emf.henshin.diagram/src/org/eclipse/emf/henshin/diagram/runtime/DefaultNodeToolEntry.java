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

import java.util.List;
import org.eclipse.gmf.runtime.emf.type.core.IElementType;
import org.eclipse.gef.palette.ToolEntry;
import org.eclipse.gef.Tool;
import org.eclipse.gmf.runtime.diagram.ui.tools.UnspecifiedTypeCreationTool;

public class DefaultNodeToolEntry extends ToolEntry {

	private final List<IElementType> elementTypes;

	public DefaultNodeToolEntry(String title, String description, List<IElementType> elementTypes) {
		super(title, description, null, null);
		this.elementTypes = elementTypes;
	}

	public Tool createTool() {
		Tool tool = new UnspecifiedTypeCreationTool(elementTypes);
		tool.setProperties(getToolProperties());
		return tool;
	}
}
