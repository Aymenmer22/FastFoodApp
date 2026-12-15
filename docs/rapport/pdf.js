const {chromium}=require('playwright');
(async()=>{const b=await chromium.launch();const p=await b.newPage();
await p.goto('file://'+process.argv[2]+'/rapport.html');await p.waitForTimeout(800);
await p.pdf({path:process.argv[2]+'/rapport-fastfood.pdf',format:'A4',printBackground:true,displayHeaderFooter:true,
headerTemplate:'<span></span>',footerTemplate:'<div style="width:100%;font-size:8px;color:#888;text-align:center;font-family:Arial">FastFood App — Rapport de projet — page <span class="pageNumber"></span> / <span class="totalPages"></span></div>',
margin:{top:'16mm',bottom:'18mm',left:'15mm',right:'15mm'}});await b.close()})()
