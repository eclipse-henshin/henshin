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

import org.eclipse.emf.common.notify.AdapterFactory;
import org.eclipse.emf.ecore.EClass;
import org.eclipse.emf.ecore.EClassifier;
import org.eclipse.emf.ecore.ENamedElement;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EStructuralFeature;
import org.eclipse.emf.edit.provider.IItemLabelProvider;
import org.eclipse.emf.edit.ui.provider.ExtendedImageRegistry;
import org.eclipse.gmf.runtime.common.ui.util.DisplayUtils;
import org.eclipse.jface.resource.ImageDescriptor;
import org.eclipse.jface.resource.ImageRegistry;
import org.eclipse.swt.graphics.Image;

public class DiagramElementTypeImages {

	private AdapterFactory myAdapterFactory;

	private ImageRegistry myImageRegistry;

	public DiagramElementTypeImages(AdapterFactory adapterFactory) {
		this(adapterFactory, null);
	}

	public DiagramElementTypeImages(AdapterFactory adapterFactory, ImageRegistry imageRegistry) {
		myAdapterFactory = adapterFactory;
		myImageRegistry = imageRegistry;
	}

	public ImageRegistry getImageRegistry() {
		if (myImageRegistry == null) {
			myImageRegistry = new ImageRegistry(DisplayUtils.getDisplay());
		}
		return myImageRegistry;
	}

	public String getImageRegistryKey(ENamedElement element) {
		return element.getName();
	}

	public Image getImage(ENamedElement element) {
		if (element == null) {
			return null;
		}
		getImageDescriptor(element); // ensures is cached in registry
		String key = getImageRegistryKey(element);
		return getImageRegistry().get(key);
	}

	public ImageDescriptor getImageDescriptor(ENamedElement element) {
		if (element == null) {
			return null;
		}
		String key = getImageRegistryKey(element);
		ImageDescriptor imageDescriptor = getImageRegistry().getDescriptor(key);
		if (imageDescriptor == null) {
			imageDescriptor = getProvidedImageDescriptor(element);
			if (imageDescriptor == null) {
				imageDescriptor = ImageDescriptor.getMissingImageDescriptor();
			}
			getImageRegistry().put(key, imageDescriptor);
		}
		return imageDescriptor;
	}

	public ImageDescriptor getProvidedImageDescriptor(ENamedElement element) {
		if (element instanceof EStructuralFeature) {
			EStructuralFeature feature = ((EStructuralFeature) element);
			EClass eContainingClass = findNotAbstractEClassOrSubClass(feature.getEContainingClass());
			EClass eType = findNotAbstractEClassOrSubClass(feature.getEType());
			if (eContainingClass != null && !eContainingClass.isAbstract()) {
				element = eContainingClass;
			} else if (eType != null && !eType.isAbstract()) {
				element = eType;
			}
		}
		if (element instanceof EClass) {
			EClass eClass = (EClass) element;
			if (!eClass.isAbstract()) {
				EObject instance = eClass.getEPackage().getEFactoryInstance().create(eClass);
				return getItemImageDescriptor(instance);
			}
		}
		// TODO : support structural features
		return null;
	}

	public ImageDescriptor getItemImageDescriptor(EObject item) {
		IItemLabelProvider labelProvider = (IItemLabelProvider) myAdapterFactory.adapt(item, IItemLabelProvider.class);
		if (labelProvider != null) {
			return ExtendedImageRegistry.getInstance().getImageDescriptor(labelProvider.getImage(item));
		}
		return null;
	}

	protected EClass findNotAbstractEClassOrSubClass(EClassifier classifier) {
		if (false == classifier instanceof EClass) {
			return null;
		}
		EClass eClass = (EClass) classifier;
		if (!eClass.isAbstract()) {
			return eClass;
		}
		for (EClassifier nextFromSameEPackage : eClass.getEPackage().getEClassifiers()) {
			if (nextFromSameEPackage instanceof EClass) {
				EClass nextEClass = (EClass) nextFromSameEPackage;
				if (!nextEClass.isAbstract() && eClass.isSuperTypeOf(nextEClass)) {
					return nextEClass;
				}
			}
		}
		return null;
	}
}
