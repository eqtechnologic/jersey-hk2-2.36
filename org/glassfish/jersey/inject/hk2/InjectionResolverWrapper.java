/*    */ package org.glassfish.jersey.inject.hk2;
/*    */ 
/*    */ import java.lang.annotation.Annotation;
/*    */ import javax.inject.Singleton;
/*    */ import org.glassfish.hk2.api.Factory;
/*    */ import org.glassfish.hk2.api.Injectee;
/*    */ import org.glassfish.hk2.api.InjectionResolver;
/*    */ import org.glassfish.hk2.api.ServiceHandle;
/*    */ import org.glassfish.jersey.internal.inject.ForeignDescriptor;
/*    */ import org.glassfish.jersey.internal.inject.ForeignDescriptorImpl;
/*    */ import org.glassfish.jersey.internal.inject.Injectee;
/*    */ import org.glassfish.jersey.internal.inject.InjecteeImpl;
/*    */ import org.glassfish.jersey.internal.inject.InjectionResolver;
/*    */ import org.glassfish.jersey.internal.util.ReflectionHelper;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ @Singleton
/*    */ public class InjectionResolverWrapper<T extends Annotation>
/*    */   implements InjectionResolver<T>
/*    */ {
/*    */   private final InjectionResolver jerseyResolver;
/*    */   
/*    */   InjectionResolverWrapper(InjectionResolver<T> jerseyResolver) {
/* 48 */     this.jerseyResolver = jerseyResolver;
/*    */   }
/*    */ 
/*    */   
/*    */   public Object resolve(Injectee injectee, ServiceHandle root) {
/* 53 */     InjecteeImpl injecteeWrapper = new InjecteeImpl();
/* 54 */     injecteeWrapper.setRequiredType(injectee.getRequiredType());
/* 55 */     injecteeWrapper.setParent(injectee.getParent());
/* 56 */     injecteeWrapper.setRequiredQualifiers(injectee.getRequiredQualifiers());
/* 57 */     injecteeWrapper.setOptional(injectee.isOptional());
/* 58 */     injecteeWrapper.setPosition(injectee.getPosition());
/* 59 */     injecteeWrapper.setFactory(ReflectionHelper.isSubClassOf(injectee.getRequiredType(), Factory.class));
/* 60 */     injecteeWrapper.setInjecteeDescriptor((ForeignDescriptor)new ForeignDescriptorImpl(injectee.getInjecteeDescriptor()));
/*    */     
/* 62 */     Object instance = this.jerseyResolver.resolve((Injectee)injecteeWrapper);
/* 63 */     if (injecteeWrapper.isFactory()) {
/* 64 */       return asFactory(instance);
/*    */     }
/* 66 */     return instance;
/*    */   }
/*    */ 
/*    */   
/*    */   private Factory asFactory(final Object instance) {
/* 71 */     return new Factory()
/*    */       {
/*    */         public Object provide() {
/* 74 */           return instance;
/*    */         }
/*    */ 
/*    */ 
/*    */         
/*    */         public void dispose(Object instance) {}
/*    */       };
/*    */   }
/*    */ 
/*    */   
/*    */   public boolean isConstructorParameterIndicator() {
/* 85 */     return this.jerseyResolver.isConstructorParameterIndicator();
/*    */   }
/*    */ 
/*    */   
/*    */   public boolean isMethodParameterIndicator() {
/* 90 */     return this.jerseyResolver.isMethodParameterIndicator();
/*    */   }
/*    */ }


/* Location:              D:\ADA24_03\ada\target\build\ReleaseKit\BaseAddOnModules\eQubeADA-4.0.0.23-SNAPSHOT\Server\Installable\lib\jakarta\thirdPartyLib\jersey-hk2-2.36.jar!\org\glassfish\jersey\inject\hk2\InjectionResolverWrapper.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */