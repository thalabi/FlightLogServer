<#function daysBetween start end>
  <#local fmt = "yyyy-MM-dd">
  <#local s = start?string(fmt)?date(fmt)>
  <#local e = end?string(fmt)?date(fmt)>
  <#return ((e?long - s?long) / 86400000)?round>
</#function>

<html>
<head>
  <title>Upcoming due components notification</title>
</head>
<body>

  <h3>The following
	  <#if (upcominDueComponents?size == 1)>
	  component
	  </#if>
	  <#if (upcominDueComponents?size > 1)>
	  ${upcominDueComponents?size} components
	  </#if>
  will be due by ${dateDue?date} or by ${hoursDue} hours:</h3>
  
  <#if currentAirtime??>
    <p style="margin: 0; color: #555555;">
      Current airtime: <b>${currentAirtime?string("0.#")} hrs</b> (as of ${.now?date})
    </p>
  </#if>  
  
  
  <table style="margin-top: 1rem;" cellspacing="10">
  <tr>
    <th>Component name/desc</th>
    <th>Performed</th>
    <th>Date due</th>
    <th>Hours due</th>
  </tr>
  
  <#list upcominDueComponents as upcominDueComponent>
  
	  <tr valign="top">

	    <td>
	    	${upcominDueComponent.name}
			<#if upcominDueComponent.description?has_content>
    			<br/><span style="color: #666666; font-size: 0.9em;">${upcominDueComponent.description}</span>
  			</#if>
  		</td>
	    <td>${(upcominDueComponent.datePerformed?date)!} - ${upcominDueComponent.hoursPerformed!} hrs</td>
		<td>
		  <#if upcominDueComponent.dateDue??>
		    <#assign days = daysBetween(.now, upcominDueComponent.dateDue)>
		    ${upcominDueComponent.dateDue?date}
		    <#if (days > 1)>
		      in ${days} days
		    <#elseif days == 1>
		      in 1 day
		    <#elseif days == 0>
		      (today)
		    <#else>
		      (${-days} ${(days == -1)?then('day', 'days')} overdue)
		    </#if>
		  </#if>
		</td>
		<td>
		  <#if upcominDueComponent.hoursDue??>
		    ${upcominDueComponent.hoursDue}
		    <#if currentAirtime??>
		      <#assign hoursLeft = upcominDueComponent.hoursDue - currentAirtime>
		      <#if (hoursLeft > 0)>
		        in ${hoursLeft?string("0.#")} hrs
		      <#elseif hoursLeft == 0>
		        (due now)
		      <#else>
		        (${(-hoursLeft)?string("0.#")} hrs overdue)
		      </#if>
		    </#if>
		  </#if>
		</td>

	  </tr>
	  
  </#list>
  
  </table>


</body>
</html>
