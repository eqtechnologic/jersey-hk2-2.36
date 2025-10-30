/*    */ package org.glassfish.jersey.inject.hk2;
/*    */ 
/*    */ import java.io.PrintWriter;
/*    */ import java.io.StringWriter;
/*    */ import javax.inject.Singleton;
/*    */ import org.glassfish.hk2.api.ErrorInformation;
/*    */ import org.glassfish.hk2.api.ErrorService;
/*    */ import org.glassfish.hk2.api.ErrorType;
/*    */ import org.glassfish.hk2.api.MultiException;
/*    */ import org.glassfish.hk2.utilities.binding.AbstractBinder;
/*    */ import org.glassfish.jersey.internal.Errors;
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
/*    */ 
/*    */ public final class JerseyErrorService
/*    */   implements ErrorService
/*    */ {
/*    */   public static final class Binder
/*    */     extends AbstractBinder
/*    */   {
/*    */     protected void configure() {
/* 46 */       bind(JerseyErrorService.class).to(ErrorService.class).in(Singleton.class);
/*    */     }
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public void onFailure(final ErrorInformation error) throws MultiException {
/*    */     final String msg;
/* 54 */     switch (error.getErrorType()) {
/*    */       case FAILURE_TO_REIFY:
/* 56 */         msg = LocalizationMessages.HK_2_REIFICATION_ERROR(error
/* 57 */             .getDescriptor().getImplementation(), printStackTrace((Throwable)error.getAssociatedException()));
/*    */         break;
/*    */       default:
/* 60 */         msg = LocalizationMessages.HK_2_UNKNOWN_ERROR(printStackTrace((Throwable)error.getAssociatedException()));
/*    */         break;
/*    */     } 
/*    */     
/*    */     try {
/* 65 */       Errors.warning(error.getInjectee(), msg);
/* 66 */     } catch (IllegalStateException ex) {
/* 67 */       Errors.process(new Runnable()
/*    */           {
/*    */             public void run() {
/* 70 */               Errors.warning(this, LocalizationMessages.HK_2_FAILURE_OUTSIDE_ERROR_SCOPE());
/* 71 */               Errors.warning(error.getInjectee(), msg);
/*    */             }
/*    */           });
/*    */     } 
/*    */   }
/*    */   
/*    */   private String printStackTrace(Throwable t) {
/* 78 */     StringWriter sw = new StringWriter();
/* 79 */     t.printStackTrace(new PrintWriter(sw));
/* 80 */     return sw.toString();
/*    */   }
/*    */ }


/* Location:              D:\ADA24_03\ada\target\build\ReleaseKit\BaseAddOnModules\eQubeADA-4.0.0.23-SNAPSHOT\Server\Installable\lib\jakarta\thirdPartyLib\jersey-hk2-2.36.jar!\org\glassfish\jersey\inject\hk2\JerseyErrorService.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */