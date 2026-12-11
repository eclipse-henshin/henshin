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

import org.eclipse.draw2d.FigureUtilities;
import org.eclipse.draw2d.geometry.Dimension;
import org.eclipse.draw2d.geometry.Rectangle;
import org.eclipse.gef.tools.CellEditorLocator;
import org.eclipse.gmf.runtime.draw2d.ui.figures.WrappingLabel;
import org.eclipse.jface.viewers.CellEditor;
import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.Control;

public class TextCellEditorLocator implements CellEditorLocator {

	private WrappingLabel myWrapLabel;

	public TextCellEditorLocator(WrappingLabel wrapLabel) {
		myWrapLabel = wrapLabel;
	}

	public WrappingLabel getWrapLabel() {
		return myWrapLabel;
	}

	public void relocate(CellEditor celleditor) {
		Control text = celleditor.getControl();
		Rectangle rect = getWrapLabel().getTextBounds().getCopy();
		getWrapLabel().translateToAbsolute(rect);
		if (getWrapLabel().isTextWrapOn() && getWrapLabel().getText().length() > 0) {
			rect.setSize(new Dimension(text.computeSize(rect.width, SWT.DEFAULT)));
		} else {
			int avr = (int) FigureUtilities.getFontMetrics(text.getFont()).getAverageCharacterWidth();
			rect.setSize(new Dimension(text.computeSize(SWT.DEFAULT, SWT.DEFAULT)).expand(avr * 2, 0));
		}
		if (!rect.equals(new Rectangle(text.getBounds()))) {
			text.setBounds(rect.x, rect.y, rect.width, rect.height);
		}
	}
}
