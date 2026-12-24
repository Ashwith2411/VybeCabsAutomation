package com.vybecabs.b2badmin;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.testng.IMethodInstance;
import org.testng.IMethodInterceptor;
import org.testng.ITestContext;

/** Apply the same module order to Eclipse project launches and Maven runs. */
public final class ModuleOrder implements IMethodInterceptor {
    @Override
    public List<IMethodInstance> intercept(List<IMethodInstance> selected, ITestContext context) {
        List<IMethodInstance> ordered = new ArrayList<>(selected);
        ordered.sort(Comparator.comparingInt(item -> item.getMethod().getPriority()));
        // Launchers can otherwise impose their discovery order on the sorted list.
        context.getCurrentXmlTest().setPreserveOrder(false);
        context.getCurrentXmlTest().setGroupByInstances(false);
        return ordered;
    }
}



