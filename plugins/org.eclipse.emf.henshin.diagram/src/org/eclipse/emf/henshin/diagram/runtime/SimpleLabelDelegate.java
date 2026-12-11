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

import org.eclipse.draw2d.Label;
import org.eclipse.draw2d.geometry.Rectangle;
import org.eclipse.gmf.runtime.diagram.ui.label.ILabelDelegate;
import org.eclipse.swt.graphics.Image;

/**
 * A delegate for a simple label.
 */
public class SimpleLabelDelegate extends ILabelDelegate.Stub {

	private final Label myLabel;

	private boolean myIsSelected;

	public SimpleLabelDelegate(final Label label) {
		super();
		myLabel = label;
	}

	@Override
	public void setFocus(final boolean b) {
		// not supported
	}

	@Override
	public void setSelected(final boolean selected) {
		// ui effect not supported
		myIsSelected = selected;
	}

	@Override
	public String getText() {
		return myLabel.getText();
	}

	@Override
	public void setIcon(final Image image, final int index) {
		if (index == 0) {
			myLabel.setIcon(image);
		}
	}

	@Override
	public void setAlignment(final int right) {
		myLabel.setLabelAlignment(right);
	}

	@Override
	public void setText(final String text) {
		myLabel.setText(text);
	}

	@Override
	public void setTextAlignment(final int alignment) {
		myLabel.setTextAlignment(alignment);
	}

	@Override
	public void setIconAlignment(final int alignment) {
		myLabel.setIconAlignment(alignment);
	}

	@Override
	public Rectangle getTextBounds() {
		Rectangle rect = myLabel.getTextBounds().getCopy();
		myLabel.translateToAbsolute(rect);
		return rect;
	}

	@Override
	public void setTextPlacement(final int placement) {
		myLabel.setTextPlacement(placement);
	}

	@Override
	public void setTextStrikeThrough(final boolean strikeThrough) {
		// not supported
	}

	@Override
	public void setTextUnderline(final boolean underline) {
		// not supported
	}

	@Override
	public Image getIcon(final int index) {
		if (index == 0) {
			return myLabel.getIcon();
		}
		return null;
	}

	@Override
	public int getIconAlignment() {
		return myLabel.getIconAlignment();
	}

	@Override
	public int getTextAlignment() {
		return myLabel.getTextAlignment();
	}

	@Override
	public int getTextPlacement() {
		return myLabel.getTextPlacement();
	}

	@Override
	public boolean hasFocus() {
		return myLabel.hasFocus();
	}

	@Override
	public boolean isSelected() {
		return myIsSelected;
	}

	@Override
	public boolean isTextStrikedThrough() {
		return false;
	}

	@Override
	public boolean isTextUnderlined() {
		return false;
	}
}

/* Copyright (c) Avaloq License AG */
